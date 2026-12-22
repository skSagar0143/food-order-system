package com.foodzie.search.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.search.api.SearchDtos.SearchResponse;
import com.foodzie.search.service.RestaurantSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/search") @RequiredArgsConstructor
public class SearchController {
 private final RestaurantSearchService search;
 @GetMapping
 public ApiResponse<SearchResponse> search(@RequestParam(defaultValue="") String q,@RequestParam double lat,@RequestParam double lon,@RequestParam(defaultValue="5") double radius,@RequestParam(defaultValue="50") int size){
  return ApiResponse.ok(search.search(q,lat,lon,radius,size));
 }
 @GetMapping("/nearby")
 public ApiResponse<SearchResponse> nearby(@RequestParam double lat,@RequestParam double lon,@RequestParam(defaultValue="5") double radius,@RequestParam(defaultValue="50") int size){
  return ApiResponse.ok(search.search("",lat,lon,radius,size));
 }
}