import React,{useState} from 'react';
import {importUsersCsv,type BulkUserImportResult} from '../../services/bulkUserService';
import {importRestaurantsCsv,type BulkRestaurantImportResult} from '../../services/bulkRestaurantService';

const ResultTable:React.FC<{rows:Array<{rowNumber:number;status:string;message:string;name?:string;email?:string}>}> = ({rows}) =>
 <div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse'}}>
  <thead><tr><th>Row</th><th>Record</th><th>Status</th><th>Message</th></tr></thead>
  <tbody>{rows.map(row=><tr key={row.rowNumber}><td>{row.rowNumber}</td><td>{row.email??row.name??'—'}</td><td>{row.status}</td><td>{row.message}</td></tr>)}</tbody>
 </table></div>;

const AdminBulkImportScreen:React.FC=()=>{
 const [userFile,setUserFile]=useState<File|null>(null);
 const [restaurantFile,setRestaurantFile]=useState<File|null>(null);
 const [userResult,setUserResult]=useState<BulkUserImportResult|null>(null);
 const [restaurantResult,setRestaurantResult]=useState<BulkRestaurantImportResult|null>(null);
 const [busy,setBusy]=useState<'users'|'restaurants'|null>(null);
 const [error,setError]=useState<string|null>(null);
 const importUsers=async(event:React.FormEvent)=>{
  event.preventDefault();if(!userFile)return;setBusy('users');setError(null);setUserResult(null);
  try{setUserResult(await importUsersCsv(userFile));}catch(ex){setError(ex instanceof Error?ex.message:'User import failed');}
  finally{setBusy(null);}
 };
 const importRestaurants=async(event:React.FormEvent)=>{
  event.preventDefault();if(!restaurantFile)return;setBusy('restaurants');setError(null);setRestaurantResult(null);
  try{setRestaurantResult(await importRestaurantsCsv(restaurantFile));}catch(ex){setError(ex instanceof Error?ex.message:'Restaurant import failed');}
  finally{setBusy(null);}
 };
 return <main style={{maxWidth:1100,margin:'0 auto',padding:24}}>
  <h1>Bulk data import</h1>
  <section style={{padding:20,border:'1px solid #e5e7eb',borderRadius:12,marginBottom:20}}>
   <h2>Import users</h2>
   <p>CSV headers: email, username, password, fullName (optional), role (optional). Allowed roles: ROLE_USER, ROLE_RESTAURANT, ROLE_DRIVER. Super-admin cannot be bulk-created.</p>
   <form onSubmit={importUsers} style={{display:'flex',gap:12,alignItems:'center',flexWrap:'wrap'}}>
    <input type="file" accept=".csv,text/csv" onChange={e=>setUserFile(e.target.files?.[0]??null)}/>
    <button disabled={busy!==null||!userFile} type="submit">{busy==='users'?'Importing…':'Import users'}</button>
   </form>
   {userResult&&<><p>Total {userResult.totalRows} · Success {userResult.successCount} · Failed {userResult.failureCount}</p><ResultTable rows={userResult.results}/></>}
  </section>
  <section style={{padding:20,border:'1px solid #e5e7eb',borderRadius:12}}>
   <h2>Import restaurants</h2>
   <p>CSV headers: name, ownerEmail, addressText, latitude, longitude, gstNo, fssaiNo. Optional: description, imageUrl. Owner must already have ROLE_RESTAURANT and must not own another restaurant.</p>
   <form onSubmit={importRestaurants} style={{display:'flex',gap:12,alignItems:'center',flexWrap:'wrap'}}>
    <input type="file" accept=".csv,text/csv" onChange={e=>setRestaurantFile(e.target.files?.[0]??null)}/>
    <button disabled={busy!==null||!restaurantFile} type="submit">{busy==='restaurants'?'Importing…':'Import restaurants'}</button>
   </form>
   {restaurantResult&&<><p>Total {restaurantResult.totalRows} · Success {restaurantResult.successCount} · Failed {restaurantResult.failureCount}</p><ResultTable rows={restaurantResult.results}/></>}
  </section>
  {error&&<p role="alert">{error}</p>}
 </main>;
};
export default AdminBulkImportScreen;
