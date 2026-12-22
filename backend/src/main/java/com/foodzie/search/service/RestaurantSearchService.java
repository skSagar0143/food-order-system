package com.foodzie.search.service;
import com.foodzie.restaurant.domain.Restaurant;
import com.foodzie.restaurant.repository.MenuItemRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import com.foodzie.search.api.SearchDtos.*;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class RestaurantSearchService {
 private final RestaurantRepository restaurants;
 private final MenuItemRepository menuItems;
 public SearchResponse search(String query,double lat,double lon,double radiusKm,int size){
  String q=query==null?"":query.trim().toLowerCase(Locale.ROOT);
  List<SearchRestaurant> results=restaurants.findAllByStatus("OPEN").stream()
   .map(r->map(r,lat,lon))
   .filter(r->r.distanceKm()<=radiusKm)
   .filter(r->q.isBlank()||r.name().toLowerCase(Locale.ROOT).contains(q)||r.menuItems().stream().anyMatch(m->m.name().toLowerCase(Locale.ROOT).contains(q)||(m.category()!=null&&m.category().toLowerCase(Locale.ROOT).contains(q))))
   .sorted(Comparator.comparingDouble(SearchRestaurant::distanceKm).thenComparing(SearchRestaurant::rating,Comparator.nullsLast(Comparator.reverseOrder())))
   .limit(Math.max(1,Math.min(size,100))).toList();
  return new SearchResponse(results);
 }
 private SearchRestaurant map(Restaurant r,double lat,double lon){
  double rLat=r.getLatitude()==null?0:r.getLatitude().doubleValue(),rLon=r.getLongitude()==null?0:r.getLongitude().doubleValue();
  double distance=haversine(lat,lon,rLat,rLon);
  var menu=menuItems.findAllByRestaurantIdAndAvailableTrue(r.getId()).stream().map(m->new MenuSummary(m.getName(),m.getCategory(),m.isVeg(),m.getRating(),m.getTotalRatings())).toList();
  return new SearchRestaurant(r.getId(),r.getName(),r.getImageUrl(),rLat,rLon,distance,r.getRating(),r.getTotalRatings(),r.getDiscount(),r.getStatus(),menu);
 }
 private double haversine(double lat1,double lon1,double lat2,double lon2){
  double r=6371,dLat=Math.toRadians(lat2-lat1),dLon=Math.toRadians(lon2-lon1);
  double a=Math.sin(dLat/2)*Math.sin(dLat/2)+Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*Math.sin(dLon/2)*Math.sin(dLon/2);
  return 2*r*Math.atan2(Math.sqrt(a),Math.sqrt(1-a));
 }
}