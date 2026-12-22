package com.foodzie.delivery.api;
import java.time.Instant;
public final class DriverDtos {
 private DriverDtos(){}
 public record RegisterDriverRequest(String vehicleType,String cityZone){}
 public record UpdateDriverStatusRequest(String status){}
 public record LocationPingRequest(double latitude,double longitude,String cityZone){}
 public record DriverResponse(String id,String fullName,String phoneNumber,String email,String vehicleType,String kycStatus,String currentStatus,String cityZone,Instant createdAt){}
}