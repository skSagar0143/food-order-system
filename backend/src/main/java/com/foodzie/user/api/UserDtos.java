package com.foodzie.user.api;
import java.math.BigDecimal;
public final class UserDtos {
 private UserDtos(){}
 public record UserProfile(String id,String email,String fullName,String phoneNumber,String avatarUrl){}
 public record UpdateProfileRequest(String fullName,String email,String phoneNumber){}
 public record SaveAddressRequest(String formattedAddress,String street,String apartment,String postCode,String label,BigDecimal latitude,BigDecimal longitude){}
 public record AddressResponse(String id,String label,String formattedAddress,BigDecimal latitude,BigDecimal longitude,boolean isDefault){}
}