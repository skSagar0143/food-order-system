import React, { useCallback, useEffect, useState } from 'react';
import { getAccessToken } from '../../services/authService';
const BASE_URL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? '';
type RefundStatus = 'PENDING' | 'UNKNOWN' | 'FAILED' | 'PROCESSING' | 'PROCESSED';
interface RefundRecord { id:string; paymentId:string; gatewayRefundId?:string; amount:number; currency:string; reason?:string; status:RefundStatus; createdAt:string; }
interface ApiResponse<T> { success:boolean; message?:string; data:T; }
async function api<T>(path:string,init:RequestInit={}):Promise<T>{
 const token=getAccessToken();if(!token)throw new Error('Please sign in as an administrator.');
 const headers=new Headers(init.headers);headers.set('Authorization',`Bearer ${token}`);
 const response=await fetch(`${BASE_URL}${path}`,{...init,headers});
 const body=await response.json() as ApiResponse<T>;
 if(!response.ok||!body.success)throw new Error(body.message??`Request failed (${response.status})`);
 return body.data;
}
const AdminPaymentsScreen:React.FC=()=>{
 const [paymentId,setPaymentId]=useState('');const [amount,setAmount]=useState('');const [reason,setReason]=useState('');
 const [status,setStatus]=useState('PENDING');const [refunds,setRefunds]=useState<RefundRecord[]>([]);
 const [busy,setBusy]=useState(false);const [message,setMessage]=useState<string|null>(null);
 const loadRefunds=useCallback(async()=>{
  try{setBusy(true);setRefunds(await api<RefundRecord[]>(`/api/admin/payments/refunds?status=${status}`));setMessage(null);}
  catch(error){setMessage(error instanceof Error?error.message:'Could not load refunds');}
  finally{setBusy(false);}
 },[status]);
 useEffect(()=>{void loadRefunds();},[loadRefunds]);
 const submitRefund=async(event:React.FormEvent)=>{
  event.preventDefault();if(!paymentId.trim()){setMessage('Enter a payment ID.');return;}
  setBusy(true);setMessage(null);
  try{
   const body:{amount?:number;reason?:string}={};if(amount.trim())body.amount=Number(amount);if(reason.trim())body.reason=reason.trim();
   await api<RefundRecord>(`/api/admin/payments/${encodeURIComponent(paymentId.trim())}/refunds`,{
    method:'POST',headers:{'Content-Type':'application/json','Idempotency-Key':crypto.randomUUID()},body:JSON.stringify(body)
   });
   setMessage('Refund request submitted to the payment gateway.');setPaymentId('');setAmount('');setReason('');await loadRefunds();
  }catch(error){setMessage(error instanceof Error?error.message:'Refund request failed');}
  finally{setBusy(false);}
 };
 const retry=async(id:string)=>{
  setBusy(true);setMessage(null);
  try{await api<RefundRecord>(`/api/admin/payments/refunds/${encodeURIComponent(id)}/retry`,{method:'POST'});setMessage('Refund retry submitted with the original idempotency key.');await loadRefunds();}
  catch(error){setMessage(error instanceof Error?error.message:'Refund retry failed');}
  finally{setBusy(false);}
 };
 const reconcile=async(id:string)=>{
  setBusy(true);setMessage(null);
  try{await api<RefundRecord>(`/api/admin/payments/refunds/${encodeURIComponent(id)}/reconcile`,{method:'POST'});setMessage('Refund status refreshed from Razorpay.');await loadRefunds();}
  catch(error){setMessage(error instanceof Error?error.message:'Reconciliation failed');}
  finally{setBusy(false);}
 };
 return <main style={{maxWidth:1100,margin:'0 auto',padding:24,color:'#1e2229'}}>
  <h1>Payment operations</h1><p>Submit full or partial refunds and reconcile pending gateway results.</p>
  <form onSubmit={submitRefund} style={{display:'grid',gap:12,maxWidth:520,padding:20,border:'1px solid #e5e7eb',borderRadius:12}}>
   <label>Payment ID<input required value={paymentId} onChange={e=>setPaymentId(e.target.value)}/></label>
   <label>Refund amount (leave blank for full remaining amount)<input type="number" min="0.01" step="0.01" value={amount} onChange={e=>setAmount(e.target.value)}/></label>
   <label>Reason<input maxLength={500} value={reason} onChange={e=>setReason(e.target.value)}/></label>
   <button disabled={busy} type="submit">{busy?'Working…':'Submit refund'}</button>
  </form>
  {message&&<p role="status">{message}</p>}
  <section style={{marginTop:28}}><h2>Refund reconciliation</h2>
   <label>Filter status <select value={status} onChange={e=>setStatus(e.target.value)}>{['PENDING','UNKNOWN','PROCESSING','FAILED'].map(v=><option key={v}>{v}</option>)}</select></label>
   <button onClick={()=>void loadRefunds()} disabled={busy}>Refresh</button>
   {refunds.length===0?<p>No refunds in this status.</p>:<div style={{overflowX:'auto'}}>
    <table style={{width:'100%',borderCollapse:'collapse',marginTop:12}}><thead><tr><th align="left">Refund</th><th align="left">Payment</th><th align="right">Amount</th><th align="left">Status</th><th>Action</th></tr></thead>
     <tbody>{refunds.map(refund=><tr key={refund.id}><td>{refund.id}</td><td>{refund.paymentId}</td><td align="right">{refund.currency} {refund.amount}</td><td>{refund.status}</td>
      <td>{refund.gatewayRefundId
       ? <button disabled={busy} onClick={()=>void reconcile(refund.id)}>Reconcile</button>
       : ['UNKNOWN','PROCESSING'].includes(refund.status)
         ? <button disabled={busy} onClick={()=>void retry(refund.id)}>Retry safely</button>
         : '—'}</td></tr>)}</tbody>
    </table>
   </div>}
  </section>
 </main>;
};
export default AdminPaymentsScreen;
