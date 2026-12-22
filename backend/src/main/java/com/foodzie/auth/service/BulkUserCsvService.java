package com.foodzie.auth.service;
import com.foodzie.auth.domain.UserRole;
import com.foodzie.auth.repository.UserAccountRepository;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
@Service @RequiredArgsConstructor
public class BulkUserCsvService {
 private static final long MAX_BYTES=5L*1024*1024;
 private static final int MAX_ROWS=1000;
 private final RegistrationService registration;
 private final UserAccountRepository users;
 public record RowResult(int rowNumber,String email,String username,String status,String message,String userId){}
 public record ImportResult(int totalRows,int successCount,int failureCount,List<RowResult> results){}
 public ImportResult importUsers(MultipartFile file){
  if(file==null||file.isEmpty()||file.getSize()>MAX_BYTES)throw new IllegalArgumentException("Upload a non-empty CSV file up to 5 MB");
  List<RowResult> results=new ArrayList<>();int success=0,failed=0;
  try(BufferedReader reader=new BufferedReader(new InputStreamReader(file.getInputStream(),StandardCharsets.UTF_8))){
   String header=reader.readLine();if(header==null)throw new IllegalArgumentException("CSV is empty");
   List<String> columns=parse(header);
   int email=columns.indexOf("email"),username=columns.indexOf("username"),password=columns.indexOf("password");
   int fullName=columns.indexOf("fullName"),role=columns.indexOf("role");
   if(email<0||username<0||password<0)throw new IllegalArgumentException("CSV must include email, username and password columns");
   String line;int row=1;
   while((line=reader.readLine())!=null){
    row++;if(line.isBlank())continue;
    if(success+failed>=MAX_ROWS)throw new IllegalArgumentException("CSV cannot exceed 1000 user rows");
    String mail="",userName="";
    try{
     List<String> cells=parse(line);
     mail=value(cells,email);userName=value(cells,username);
     String rawPassword=value(cells,password),name=value(cells,fullName);
     if(mail.isBlank()||!mail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
       ||userName.isBlank()||rawPassword.length()<8)
      throw new IllegalArgumentException("Valid email, username and password (min 8 chars) are required");
     if(name.isBlank())name=userName;
     String roleName=value(cells,role);
     UserRole selected=roleName.isBlank()?UserRole.ROLE_USER:UserRole.valueOf(roleName);
     if(selected==UserRole.ROLE_ADMIN)throw new IllegalArgumentException("Bulk import cannot create super-admin accounts");
     var created=registration.registerCustomer(mail,userName,name,rawPassword);
     created.setRole(selected);users.save(created);
     results.add(new RowResult(row,mail,userName,"SUCCESS","User created",created.getId()));success++;
    }catch(Exception ex){
     results.add(new RowResult(row,mail,userName,"FAILED",ex.getMessage()==null?"Invalid row":ex.getMessage(),null));failed++;
    }
   }
  }catch(java.io.IOException ex){throw new IllegalArgumentException("Could not read CSV file",ex);}
  return new ImportResult(success+failed,success,failed,results);
 }
 private String value(List<String> cells,int index){return index<0||index>=cells.size()?"":cells.get(index).trim();}
 private List<String> parse(String line){
  List<String> values=new ArrayList<>();StringBuilder current=new StringBuilder();boolean quoted=false;
  for(int i=0;i<line.length();i++){char c=line.charAt(i);
   if(c=='"'){if(quoted&&i+1<line.length()&&line.charAt(i+1)=='"'){current.append('"');i++;}else quoted=!quoted;}
   else if(c==','&&!quoted){values.add(current.toString());current.setLength(0);}else current.append(c);
  }
  if(quoted)throw new IllegalArgumentException("Unterminated quoted CSV value");
  values.add(current.toString());return values;
 }
}