# CSV format for bulk user import

Upload through the super-admin Bulk User Import page. Header names are case-sensitive:

```csv
email,username,password,fullName,role
customer@example.com,customer01,ChangeMe123!,Customer One,ROLE_USER
restaurant@example.com,restaurant01,ChangeMe123!,Restaurant Owner,ROLE_RESTAURANT
driver@example.com,driver01,ChangeMe123!,Delivery Driver,ROLE_DRIVER
```

Maximum upload: 5 MB and 1,000 rows. Passwords are processed for account creation and are not included in the result. Do not commit or retain CSV files containing plaintext passwords. 
