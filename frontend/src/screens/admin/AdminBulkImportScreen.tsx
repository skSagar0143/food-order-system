import React,{useState} from 'react';
import {importUsersCsv,type BulkUserImportResult} from '../../services/bulkUserService';
const AdminBulkImportScreen:React.FC=()=>{
 const [file,setFile]=useState<File|null>(null);const [result,setResult]=useState<BulkUserImportResult|null>(null);
 const [busy,setBusy]=useState(false);const [error,setError]=useState<string|null>(null);
 const submit=async(event:React.FormEvent)=>{
  event.preventDefault();if(!file){setError('Choose a CSV file first.');return;}
  setBusy(true);setError(null);setResult(null);
  try{setResult(await importUsersCsv(file));}catch(ex){setError(ex instanceof Error?ex.message:'Import failed');}
  finally{setBusy(false);}
 };
 return <main style={{maxWidth:1100,margin:'0 auto',padding:24}}>
  <h1>Bulk user import</h1>
  <p>Upload a CSV containing email, username, password, fullName (optional), and role (optional).</p>
  <p>Allowed roles: ROLE_USER, ROLE_RESTAURANT, ROLE_DRIVER. Super-admin accounts cannot be created through bulk import.</p>
  <form onSubmit={submit} style={{display:'flex',gap:12,alignItems:'center',flexWrap:'wrap'}}>
   <input type="file" accept=".csv,text/csv" onChange={e=>setFile(e.target.files?.[0]??null)}/>
   <button disabled={busy||!file} type="submit">{busy?'Importing…':'Import users'}</button>
  </form>
  {error&&<p role="alert">{error}</p>}
  {result&&<>
   <h2>Import summary</h2>
   <p>Total: {result.totalRows} · Successful: {result.successCount} · Failed: {result.failureCount}</p>
   <div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse'}}>
    <thead><tr><th>Row</th><th>Email</th><th>Username</th><th>Status</th><th>Message</th></tr></thead>
    <tbody>{result.results.map(row=><tr key={row.rowNumber}><td>{row.rowNumber}</td><td>{row.email}</td><td>{row.username}</td><td>{row.status}</td><td>{row.message}</td></tr>)}</tbody>
   </table></div>
  </>}
 </main>;
};
export default AdminBulkImportScreen;
