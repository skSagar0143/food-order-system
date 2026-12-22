import { getAccessToken } from './authService';
const BASE_URL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? '';
declare global { interface Window { firebase?: any; } }
interface PushConfig { firebaseConfig: Record<string,string>; vapidKey:string; }
interface ApiResponse<T>{success:boolean;message?:string;data:T;}
async function pushConfig():Promise<PushConfig>{
 const response=await fetch(`${BASE_URL}/api/v1/push-config`);
 const result=await response.json() as ApiResponse<PushConfig>;
 if(!response.ok||!result.success)throw new Error(result.message??'Browser push is not configured.');
 return result.data;
}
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
export async function enableBrowserPush():Promise<void>{
 if(!('Notification' in window)||!('serviceWorker' in navigator))throw new Error('This browser does not support push notifications.');
 const permission=await Notification.requestPermission();
 if(permission!=='granted')throw new Error('Notification permission was not granted.');
 const config=await pushConfig();
 if(!window.firebase)throw new Error('Firebase Messaging SDK is unavailable.');
 const firebase=window.firebase;
 const app=firebase.apps.length?firebase.app():firebase.initializeApp(config.firebaseConfig);
 const registration=await navigator.serviceWorker.register('/firebase-messaging-sw.js');
 const messaging=firebase.messaging(app);
 const token=await messaging.getToken({vapidKey:config.vapidKey,serviceWorkerRegistration:registration});
 if(!token)throw new Error('Firebase did not issue a browser push token.');
 await registerPushToken(token,'WEB',navigator.userAgent.slice(0,120));
}
export async function disableBrowserPush():Promise<void>{
 if(!window.firebase||!('serviceWorker' in navigator))return;
 const config=await pushConfig();
 const firebase=window.firebase;
 const app=firebase.apps.length?firebase.app():firebase.initializeApp(config.firebaseConfig);
 const messaging=firebase.messaging(app);
 const token=await messaging.getToken({vapidKey:config.vapidKey});
 if(token){await unregisterPushToken(token);await messaging.deleteToken();}
}
