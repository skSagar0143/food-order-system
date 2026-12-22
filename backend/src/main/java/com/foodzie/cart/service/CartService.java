package com.foodzie.cart.service;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.cart.api.CartDtos.*;
import com.foodzie.cart.domain.Cart;
import com.foodzie.cart.domain.CartItem;
import com.foodzie.cart.repository.CartRepository;
import com.foodzie.restaurant.repository.MenuItemRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor @Slf4j
public class CartService {
 private final CartRepository carts;
 private final UserAccountRepository users;
 private final RestaurantRepository restaurants;
 private final MenuItemRepository menuItems;
 @Transactional
 public CartResponse getCart(String email){
  var user=user(email);
  Cart cart=carts.findByUserId(user.getId()).orElseGet(()->carts.save(Cart.builder().userId(user.getId()).items(new ArrayList<>()).build()));
  return response(cart,email);
 }
 @Transactional
 public CartResponse addItem(String email,AddItemRequest request){
  if(request.quantity()==null||request.quantity()<1||request.quantity()>99)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantity must be between 1 and 99");
  var user=user(email);
  var restaurant=restaurants.findById(request.restaurantId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  var menu=menuItems.findById(request.itemId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Menu item not found"));
  if(!menu.isAvailable()||!menu.getRestaurant().getId().equals(restaurant.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Menu item is unavailable for this restaurant");
  Cart cart=carts.findByUserId(user.getId()).orElseGet(()->Cart.builder().userId(user.getId()).items(new ArrayList<>()).build());
  if(cart.getRestaurantId()!=null&&!cart.getRestaurantId().equals(restaurant.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Cart can contain items from only one restaurant. Clear the cart first.");
  cart.setRestaurantId(restaurant.getId());
  CartItem existing=cart.getItems().stream().filter(i->i.getMenuItemId().equals(menu.getId())).findFirst().orElse(null);
  if(existing==null)cart.getItems().add(CartItem.builder().cart(cart).menuItemId(menu.getId()).itemName(menu.getName()).quantity(request.quantity()).unitPrice(menu.getPrice()).build());
  else existing.setQuantity(existing.getQuantity()+request.quantity());
  return response(carts.save(cart),email);
 }
 @Transactional
 public CartResponse updateItem(String email,String itemId,Integer quantity){
  if(quantity==null||quantity<0||quantity>99)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantity must be between 0 and 99");
  Cart cart=ownedCart(email);
  CartItem item=cart.getItems().stream().filter(i->i.getMenuItemId().equals(itemId)).findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cart item not found"));
  if(quantity==0)cart.getItems().remove(item);else item.setQuantity(quantity);
  if(cart.getItems().isEmpty())cart.setRestaurantId(null);
  return response(carts.save(cart),email);
 }
 @Transactional
 public CartResponse removeItem(String email,String itemId){return updateItem(email,itemId,0);}
 @Transactional
 public void clearCart(String email){Cart cart=ownedCart(email);cart.getItems().clear();cart.setRestaurantId(null);carts.save(cart);}
 private Cart ownedCart(String email){var user=user(email);return carts.findByUserId(user.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cart not found"));}
 private com.foodzie.auth.domain.UserAccount user(String email){return users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));}
 private CartResponse response(Cart cart,String email){
  var items=cart.getItems().stream().map(i->new CartItemResponse(i.getMenuItemId(),i.getItemName(),i.getQuantity(),i.getUnitPrice(),i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))).toList();
  BigDecimal total=items.stream().map(CartItemResponse::subtotal).reduce(BigDecimal.ZERO,BigDecimal::add);
  int count=items.stream().mapToInt(CartItemResponse::quantity).sum();
  return new CartResponse(cart.getId(),email,cart.getRestaurantId(),items,total,count,cart.getCreatedAt(),cart.getUpdatedAt());
 }
}