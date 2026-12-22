import React,{useCallback,useEffect,useState} from 'react';
import {getAccessToken} from '../../services/authService';
const BASE_URL=(import.meta.env.VITE_API_BASE_URL as string|undefined)??'';
interface AuditLog{ id:number;userId?:string;actorEmail?:string;action:string;resource?:string;resourceId?:string;ipAddress?:string;userAgent?:string;status:string;details?:string;createdAt:string;}
interface Page<T>{content:T[];totalPages:number;totalElements:number;number:number;}
interface ApiResponse<T>{success:boolean;message?:string;data:T;}
const AdminAuditLogsScreen:React.FC=()=>{
 const [rows,setRows]=useState<AuditLog[]>([]);const [action,setAction]=useState('');const [userId,setUserId]=useState('');
 const [page,setPage]=useState(0);const [totalPages,setTotalPages]=useState(0);const [busy,setBusy]=useState(false);const [error,setError]=useState<string|null>(null);
 const load=useCallback(async()=>{
  const token=getAccessToken();if(!token){setError('Administrator sign-in required.');return;}
  setBusy(true);setError(null);
  try{
   const params=new URLSearchParams({page:String(page),size:'50'});if(action.trim())params.set('action',action.trim());if(userId.trim())params.set('userId',userId.trim());
   const response=await fetch(`${BASE_URL}/api/admin/audit-logs?${params}`,{headers:{Authorization:`Bearer ${token}`}});
   const result=await response.json() as ApiResponse<Page<AuditLog>>;
   if(!response.ok||!result.success)throw new Error(result.message??'Audit log request failed');
   setRows(result.data.content);setTotalPages(result.data.totalPages);
  }catch(ex){setError(ex instanceof Error?ex.message:'Could not load audit logs');}
  finally{setBusy(false);}
 },[action,userId,page]);
 useEffect(()=>{void load();},[load]);
 return <main style={{maxWidth:1200,margin:'0 auto',padding:24}}>
  <h1>Audit logs</h1><p>Authentication and account-security activity.</p>
  <div style={{display:'flex',gap:10,flexWrap:'wrap',marginBottom:16}}>
   <input placeholder="Filter by action" value={action} onChange={e=>{setAction(e.target.value);setPage(0);}}/>
   <input placeholder="Filter by user ID" value={userId} onChange={e=>{setUserId(e.target.value);setPage(0);}}/>
   <button disabled={busy} onClick={()=>void load()}>Refresh</button>
  </div>
  {error&&<p role="alert">{error}</p>}
  {rows.length===0&&!busy?<p>No audit events found.</p>:<div style={{overflowX:'auto'}}>
   <table style={{width:'100%',borderCollapse:'collapse'}}><thead><tr><th>Time</th><th>Actor</th><th>Action</th><th>Resource</th><th>Status</th><th>Details</th></tr></thead>
    <tbody>{rows.map(row=><tr key={row.id}><td>{new Date(row.createdAt).toLocaleString()}</td><td>{row.actorEmail??row.userId??'—'}</td><td>{row.action}</td><td>{row.resource??'—'} {row.resourceId??''}</td><td>{row.status}</td><td><code>{row.details??'{}'}</code></td></tr>)}</tbody>
   </table>
  </div>}
  <div style={{display:'flex',gap:12,alignItems:'center',marginTop:16}}>
   <button disabled={busy||page===0} onClick={()=>setPage(p=>p-1)}>Previous</button><span>Page {page+1} of {Math.max(1,totalPages)}</span>
   <button disabled={busy||page+1>=totalPages} onClick={()=>setPage(p=>p+1)}>Next</button>
  </div>
 </main>;
};
export default AdminAuditLogsScreen;
