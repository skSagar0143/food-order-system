import { getAccessToken } from './authService';
const BASE_URL=(import.meta.env.VITE_API_BASE_URL as string|undefined)??'';
export interface BulkUserImportResult { totalRows:number;successCount:number;failureCount:number;results:Array<{rowNumber:number;email:string;username:string;status:string;message:string;userId?:string}>; }
export async function importUsersCsv(file:File):Promise<BulkUserImportResult>{
 const token=getAccessToken();if(!token)throw new Error('Administrator sign-in required.');
 const form=new FormData();form.append('file',file);
 const response=await fetch(`${BASE_URL}/api/v1/auth/bulk/import-csv`,{method:'POST',headers:{Authorization:`Bearer ${token}`},body:form});
 const result=await response.json() as {success:boolean;message?:string;data:BulkUserImportResult};
 if(!response.ok||!result.success)throw new Error(result.message??'Bulk user import failed');
 return result.data;
}