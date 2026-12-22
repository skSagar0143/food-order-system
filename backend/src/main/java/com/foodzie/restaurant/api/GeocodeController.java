package com.foodzie.restaurant.api;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
@RestController
public class GeocodeController {
 private final RestClient client=RestClient.create();
 public record AddressDetail(String suburb,String cityDistrict,String city,String state,String postcode,String country,String countryCode){}
 public record GeocodeResponse(Long placeId,String osmType,Long osmId,double latitude,double longitude,String category,String type,String displayName,AddressDetail address,List<String> boundingBox){}
 @GetMapping("/api/geocode")
 public GeocodeResponse reverse(@RequestParam double lat,@RequestParam double lng){
  if(lat < -90||lat>90||lng < -180||lng>180)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid coordinates");
  try{
   Map<?,?> raw=client.get().uri(uri->uri.scheme("https").host("nominatim.openstreetmap.org").path("/reverse").queryParam("format","jsonv2").queryParam("lat",lat).queryParam("lon",lng).queryParam("addressdetails",1).build())
    .header("User-Agent","FoodzieLocal/1.0").retrieve().body(Map.class);
   if(raw==null)throw new IllegalStateException("Empty geocoding response");
   Map<?,?> a=raw.get("address") instanceof Map<?,?> m?m:Map.of();
   AddressDetail address=new AddressDetail(str(a.get("suburb")),str(a.get("city_district")),str(a.get("city")),str(a.get("state")),str(a.get("postcode")),str(a.get("country")),str(a.get("country_code")));
   List<String> box=raw.get("boundingbox") instanceof List<?> l?l.stream().map(String::valueOf).toList():List.of();
   return new GeocodeResponse(number(raw.get("place_id")),str(raw.get("osm_type")),number(raw.get("osm_id")),Double.parseDouble(String.valueOf(raw.get("lat"))),Double.parseDouble(String.valueOf(raw.get("lon"))),str(raw.get("category")),str(raw.get("type")),str(raw.get("display_name")),address,box);
  }catch(ResponseStatusException e){throw e;}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Reverse geocoding is temporarily unavailable");}
 }
 private String str(Object v){return v==null?null:String.valueOf(v);}
 private Long number(Object v){try{return v==null?null:Long.valueOf(String.valueOf(v));}catch(Exception e){return null;}}
}