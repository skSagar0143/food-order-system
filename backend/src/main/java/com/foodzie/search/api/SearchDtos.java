package com.foodzie.search.api;
import java.util.List;
public final class SearchDtos {
 private SearchDtos(){}
 public record MenuSummary(String name,String category,boolean isVeg,java.math.BigDecimal rating,Integer totalRatings){}
 public record SearchRestaurant(String restaurantId,String name,String imageUrl,double latitude,double longitude,double distanceKm,java.math.BigDecimal rating,Integer totalRatings,String discount,String status,List<MenuSummary> menuItems){}
 public record SearchResponse(List<SearchRestaurant> results){}
}