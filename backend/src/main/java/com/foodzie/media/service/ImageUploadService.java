package com.foodzie.media.service;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor
public class ImageUploadService {
 public record UploadedImage(String secureUrl,String publicId){}
 private final ObjectProvider<Cloudinary> cloudinaryProvider;
 public UploadedImage upload(MultipartFile file){
  if(file==null||file.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Image file is required");
  if(file.getSize()>10L*1024*1024)throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Image must be 10 MB or smaller");
  String type=file.getContentType();
  if(type==null||!type.startsWith("image/"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only image files are accepted");
  Cloudinary cloudinary=cloudinaryProvider.getIfAvailable();
  if(cloudinary==null)throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Image storage is not configured. Set Cloudinary credentials.");
  try{
   Map<?,?> result=cloudinary.uploader().upload(file.getBytes(),ObjectUtils.asMap("folder","foodzie","resource_type","image"));
   return new UploadedImage(String.valueOf(result.get("secure_url")),String.valueOf(result.get("public_id")));
  }catch(Exception ex){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Image upload failed");}
 }
}