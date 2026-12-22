# CSV format for bulk restaurant import

Upload through the super-admin Bulk Data Import page. Header names are case-sensitive.

```csv
name,ownerEmail,addressText,latitude,longitude,gstNo,fssaiNo,description,imageUrl
Sample Kitchen,owner@example.com,MG Road Bengaluru,12.9716,77.5946,29ABCDE1234F1Z5,12345678901234,North Indian meals,
```

The owner account must already exist with role `ROLE_RESTAURANT` and must not already own a restaurant. GSTIN must be valid in shape and FSSAI must contain 14 digits. New restaurants are created closed and can be opened by the owner after verifying the profile. Maximum 5 MB and 1,000 rows.
