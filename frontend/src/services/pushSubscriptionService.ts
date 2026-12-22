import { getAccessToken } from './authService';
const BASE_URL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? '';
async function pushRequest(path:string,method:string,body?:unknown):Promise<void>{
 const token=getAccessToken();if(!token)throw new Error('Sign in before managing push notifications.');
 const response=await fetch(`${BASE_URL}${path}`,{
  method,headers:{Authorization:`Bearer ${token}`,...(body?{'Content-Type':'application/json'}:{})},
  ...(body?{body:JSON.stringify(body)}:{})
 });
 if(!response.ok)throw new Error(`Push subscription request failed (${response.status})`);
}
export function registerPushToken(token:string,platform:'WEB'|'ANDROID'|'IOS',deviceName?:string):Promise<void>{
 return pushRequest('/api/v1/push-subscriptions','POST',{token,platform,deviceName});
}
export function unregisterPushToken(token:string):Promise<void>{
 return pushRequest(`/api/v1/push-subscriptions?token=${encodeURIComponent(token)}`,'DELETE');
}