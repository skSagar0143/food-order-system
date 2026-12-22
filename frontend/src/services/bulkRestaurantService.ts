import {getAccessToken} from './authService';
const BASE_URL=(import.meta.env.VITE_API_BASE_URL as string|undefined)??'';
export interface BulkRestaurantImportResult{totalRows:number;successCount:number;failureCount:number;results:Array<{rowNumber:number;name:string;ownerEmail:string;status:string;message:string;restaurantId?:string}>;}
export async function importRestaurantsCsv(file:File):Promise<BulkRestaurantImportResult>{
 const token=getAccessToken();if(!token)throw new Error('Administrator sign-in required.');
 const form=new FormData();form.append('file',file);
 const response=await fetch(`${BASE_URL}/api/admin/bulk-import/restaurants-csv`,{method:'POST',headers:{Authorization:`Bearer ${token}`},body:form});
 const result=await response.json() as {success:boolean;message?:string;data:BulkRestaurantImportResult};
 if(!response.ok||!result.success)throw new Error(result.message??'Restaurant import failed');return result.data;
}