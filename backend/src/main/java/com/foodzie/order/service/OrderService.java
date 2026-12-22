package com.foodzie.order.service;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.order.api.OrderDtos.*;
import com.foodzie.order.domain.FoodOrder;
import com.foodzie.order.domain.OrderItem;
import com.foodzie.order.repository.FoodOrderRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.foodzie.restaurant.repository.MenuItemRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import com.foodzie.user.repository.UserAddressRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor @Slf4j
public class OrderService {
 private static final BigDecimal DELIVERY_FEE=new BigDecimal("30.00");
 private static final BigDecimal TAX_RATE=new BigDecimal("0.18");
 private final FoodOrderRepository orders;
 private final UserAccountRepository users;
 private final UserAddressRepository addresses;
 private final RestaurantRepository restaurants;
 private final MenuItemRepository menuItems;
 private final ApplicationEventPublisher events;
 @Transactional
 public OrderResponse create(String email,CreateOrderRequest request){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  var restaurant=restaurants.findById(request.restaurantId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  if(!"OPEN".equals(restaurant.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Restaurant is currently closed");
  addresses.findByIdAndUserId(request.deliveryAddressId(),user.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Delivery address does not belong to this user"));
  if(request.items()==null||request.items().isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Order must contain at least one item");
  List<OrderItem> items=new ArrayList<>();BigDecimal subtotal=BigDecimal.ZERO;
  for(var line:request.items()){
   if(line.quantity()==null||line.quantity()<1||line.quantity()>99)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid item quantity");
   var menu=menuItems.findById(line.menuItemId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Menu item not found"));
   if(!menu.isAvailable()||!menu.getRestaurant().getId().equals(restaurant.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Menu item is not available from this restaurant");
   BigDecimal price=menu.getPrice();
   subtotal=subtotal.add(price.multiply(BigDecimal.valueOf(line.quantity())));
   items.add(OrderItem.builder().menuItemId(menu.getId()).itemName(menu.getName()).quantity(line.quantity()).priceAtPurchase(price).build());
  }
  BigDecimal tax=subtotal.multiply(TAX_RATE).setScale(2,RoundingMode.HALF_UP);
  FoodOrder order=FoodOrder.builder().userId(user.getId()).restaurantId(restaurant.getId()).deliveryAddressId(request.deliveryAddressId())
   .status("AWAITING_PAYMENT").foodSubtotal(subtotal).deliveryFee(DELIVERY_FEE).gstAmount(tax).totalAmount(subtotal.add(DELIVERY_FEE).add(tax))
   .notes(request.notes()).items(items).build();
  items.forEach(i->i.setOrder(order));
  FoodOrder saved=orders.save(order);
  events.publishEvent(new OrderLifecycleEvent(saved.getId(),saved.getUserId(),saved.getRestaurantId(),saved.getStatus(),saved.getTotalAmount(),java.time.Instant.now()));
  return response(saved,email);
 }
 @Transactional(readOnly=true)
 public Page<OrderResponse> mine(String email,Pageable pageable){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  return orders.findAllByUserIdOrderByCreatedAtDesc(user.getId(),pageable).map(o->response(o,email));
 }
 @Transactional(readOnly=true)
 public OrderResponse getMine(String email,String orderId){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  FoodOrder o=orders.findById(orderId).filter(x->x.getUserId().equals(user.getId())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  return response(o,email);
 }
 @Transactional
 public OrderResponse updateStatus(String email,String orderId,String status){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  FoodOrder o=orders.findById(orderId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  var restaurant=restaurants.findById(o.getRestaurantId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  boolean admin=user.getRole().name().equals("ROLE_ADMIN");
  boolean restaurantOwner=user.getRole().name().equals("ROLE_RESTAURANT")&&restaurant.getOwnerUserId().equals(user.getId());
  boolean assignedDriver=user.getRole().name().equals("ROLE_DRIVER")&&user.getId().equals(o.getDriverUserId());
  boolean customerCancel=user.getId().equals(o.getUserId())&&"CANCELLED".equals(status)&&java.util.List.of("AWAITING_PAYMENT","PENDING").contains(o.getStatus());
  if(!(admin||restaurantOwner||assignedDriver||customerCancel))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot update this order");
  boolean valid=switch(o.getStatus()){
   case "AWAITING_PAYMENT" -> admin&&"CANCELLED".equals(status)||customerCancel;
   case "PENDING" -> admin&&java.util.List.of("CONFIRMED","CANCELLED").contains(status)||restaurantOwner&&"CANCELLED".equals(status)||customerCancel;
   case "ACCEPTED" -> admin&&java.util.List.of("PREPARING","READY_FOR_PICKUP","CANCELLED").contains(status)||restaurantOwner&&java.util.List.of("PREPARING","CANCELLED").contains(status);
   case "PREPARING" -> admin&&"READY_FOR_PICKUP".equals(status)||restaurantOwner&&"READY_FOR_PICKUP".equals(status);
   case "DRIVER_ASSIGNED" -> admin&&"OUT_FOR_DELIVERY".equals(status)||assignedDriver&&"OUT_FOR_DELIVERY".equals(status);
   case "OUT_FOR_DELIVERY" -> admin&&"DELIVERED".equals(status)||assignedDriver&&"DELIVERED".equals(status);
   default -> false;
  };
  if(!valid)throw new ResponseStatusException(HttpStatus.CONFLICT,"Invalid order status transition");
  o.setStatus(status);FoodOrder saved=orders.save(o);
  events.publishEvent(new OrderLifecycleEvent(saved.getId(),saved.getUserId(),saved.getRestaurantId(),saved.getStatus(),saved.getTotalAmount(),java.time.Instant.now()));
  return response(saved,null);
 }
 @Transactional(readOnly=true)
 public Page<OrderResponse> restaurantOrders(String email,String restaurantId,Pageable pageable){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  var restaurant=restaurants.findById(restaurantId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  boolean admin="ROLE_ADMIN".equals(user.getRole().name());
  if(!admin&&!restaurant.getOwnerUserId().equals(user.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot view orders for this restaurant");
  return orders.findAllByRestaurantIdOrderByCreatedAtDesc(restaurantId,pageable).map(o->response(o,null));
 }
 @Transactional
 public OrderResponse restaurantDecision(String email,String orderId,boolean accepted,String reason,Integer estimatedPrepTimeMinutes){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  FoodOrder order=orders.findById(orderId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  var restaurant=restaurants.findById(order.getRestaurantId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  if(!restaurant.getOwnerUserId().equals(user.getId())&&!user.getRole().name().equals("ROLE_ADMIN"))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not your restaurant order");
  if(!"PENDING".equals(order.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Order is no longer awaiting restaurant decision");
  order.setStatus(accepted?"ACCEPTED":"CANCELLED");
  if(!accepted&&reason!=null)order.setNotes(reason);
  if(accepted&&estimatedPrepTimeMinutes!=null&& (estimatedPrepTimeMinutes<5||estimatedPrepTimeMinutes>180))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Preparation time must be between 5 and 180 minutes");
  FoodOrder saved=orders.save(order);
  events.publishEvent(new OrderLifecycleEvent(saved.getId(),saved.getUserId(),saved.getRestaurantId(),saved.getStatus(),saved.getTotalAmount(),java.time.Instant.now()));
  return response(saved,email);
 }
 private OrderResponse response(FoodOrder o,String email){
  var items=o.getItems().stream().map(i->new OrderItemResponse(i.getMenuItemId(),i.getItemName(),i.getQuantity(),i.getPriceAtPurchase())).toList();
  String resolvedEmail=email!=null?email:users.findById(o.getUserId()).map(u->u.getEmail()).orElse("");
  return new OrderResponse(o.getId(),o.getId(),o.getRestaurantId(),resolvedEmail,o.getStatus(),o.getTotalAmount(),o.getCurrency(),items,o.getCreatedAt());
 }
}