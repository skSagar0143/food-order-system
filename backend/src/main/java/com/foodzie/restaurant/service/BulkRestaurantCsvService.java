package com.foodzie.restaurant.service;
import com.foodzie.auth.domain.UserRole;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.restaurant.domain.Restaurant;
import com.foodzie.restaurant.repository.RestaurantRepository;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
@Service @RequiredArgsConstructor
public class BulkRestaurantCsvService {
 private static final long MAX_BYTES=5L*1024*1024;private static final int MAX_ROWS=1000;
 private final RestaurantRepository restaurants;private final UserAccountRepository users;
 public record RowResult(int rowNumber,String name,String ownerEmail,String status,String message,String restaurantId){}
 public record ImportResult(int totalRows,int successCount,int failureCount,List<RowResult> results){}
 public ImportResult importRestaurants(MultipartFile file){
  if(file==null||file.isEmpty()||file.getSize()>MAX_BYTES)throw new IllegalArgumentException("Upload a non-empty CSV file up to 5 MB");
  List<RowResult> results=new ArrayList<>();int success=0,failed=0;
  try(BufferedReader reader=new BufferedReader(new InputStreamReader(file.getInputStream(),StandardCharsets.UTF_8))){
   String header=reader.readLine();if(header==null)throw new IllegalArgumentException("CSV is empty");
   List<String> columns=parse(header);
   int name=columns.indexOf("name"),owner=columns.indexOf("ownerEmail"),address=columns.indexOf("addressText");
   int lat=columns.indexOf("latitude"),lon=columns.indexOf("longitude"),description=columns.indexOf("description");
   int gst=columns.indexOf("gstNo"),fssai=columns.indexOf("fssaiNo"),image=columns.indexOf("imageUrl");
   if(name<0||owner<0||address<0||lat<0||lon<0||gst<0||fssai<0)
    throw new IllegalArgumentException("CSV must include name, ownerEmail, addressText, latitude, longitude, gstNo and fssaiNo columns");
   String line;int row=1;
   while((line=reader.readLine())!=null){
    row++;if(line.isBlank())continue;if(success+failed>=MAX_ROWS)throw new IllegalArgumentException("CSV cannot exceed 1000 rows");
    String restaurantName="",ownerEmail="";
    try{
     List<String> cells=parse(line);restaurantName=value(cells,name);ownerEmail=value(cells,owner);
     String addressText=value(cells,address),gstNo=value(cells,gst),fssaiNo=value(cells,fssai);
     BigDecimal latitude=new BigDecimal(value(cells,lat)),longitude=new BigDecimal(value(cells,lon));
     if(restaurantName.isBlank()||restaurantName.length()>180||addressText.isBlank())throw new IllegalArgumentException("name and addressText are required");
     if(latitude.compareTo(BigDecimal.valueOf(-90))<0||latitude.compareTo(BigDecimal.valueOf(90))>0
       ||longitude.compareTo(BigDecimal.valueOf(-180))<0||longitude.compareTo(BigDecimal.valueOf(180))>0)
      throw new IllegalArgumentException("latitude or longitude is out of range");
     if(!gstNo.matches("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][A-Z0-9]Z[A-Z0-9]$"))throw new IllegalArgumentException("gstNo is not a valid GSTIN format");
     if(!fssaiNo.matches("^\\d{14}$"))throw new IllegalArgumentException("fssaiNo must contain 14 digits");
     var account=users.findByEmailIgnoreCaseAndDeletedAtIsNull(ownerEmail)
       .orElseThrow(()->new IllegalArgumentException("Owner account does not exist"));
     if(account.getRole()!=UserRole.ROLE_RESTAURANT)throw new IllegalArgumentException("Owner must have ROLE_RESTAURANT");
     if(restaurants.findByOwnerUserId(account.getId()).isPresent())throw new IllegalArgumentException("Owner already has a restaurant");
     Restaurant restaurant=Restaurant.builder().ownerUserId(account.getId()).name(restaurantName)
       .description(value(cells,description)).addressText(addressText).latitude(latitude).longitude(longitude)
       .gstNo(gstNo).fssaiNo(fssaiNo).imageUrl(blankToNull(value(cells,image))).status("CLOSED").build();
     Restaurant saved=restaurants.save(restaurant);
     results.add(new RowResult(row,restaurantName,ownerEmail,"SUCCESS","Restaurant created",saved.getId()));success++;
    }catch(Exception ex){results.add(new RowResult(row,restaurantName,ownerEmail,"FAILED",ex.getMessage()==null?"Invalid row":ex.getMessage(),null));failed++;}
   }
  }catch(java.io.IOException ex){throw new IllegalArgumentException("Could not read CSV file",ex);}
  return new ImportResult(success+failed,success,failed,results);
 }
 private String value(List<String> values,int index){return index<0||index>=values.size()?"":values.get(index).trim();}
 private String blankToNull(String v){return v.isBlank()?null:v;}
 private List<String> parse(String line){
  List<String> values=new ArrayList<>();StringBuilder current=new StringBuilder();boolean quoted=false;
  for(int i=0;i<line.length();i++){char c=line.charAt(i);if(c=='"'){if(quoted&&i+1<line.length()&&line.charAt(i+1)=='"'){current.append('"');i++;}else quoted=!quoted;}else if(c==','&&!quoted){values.add(current.toString());current.setLength(0);}else current.append(c);}
  if(quoted)throw new IllegalArgumentException("Unterminated quoted CSV value");values.add(current.toString());return values;
 }
}