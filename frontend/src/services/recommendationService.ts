import { getAccessToken } from './authService';
const BASE_URL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? '';
export interface RestaurantRecommendation {
 restaurantId:string; name:string; description?:string; imageUrl?:string;
 rating:number; popularityScore:number; preferenceScore:number;
}
interface ApiResponse<T>{success:boolean;message?:string;data:T;timestamp:string;}
export async function fetchRecommendations(limit=10):Promise<RestaurantRecommendation[]>{
 const token=getAccessToken();
 if(!token) throw new Error('Sign in to view your recommendations.');
 const response=await fetch(`${BASE_URL}/api/recommendations?limit=${encodeURIComponent(limit)}`,{
  headers:{Authorization:`Bearer ${token}`}
 });
 const payload=await response.json() as ApiResponse<RestaurantRecommendation[]>;
 if(!response.ok||!payload.success) throw new Error(payload.message??`Recommendation request failed (${response.status})`);
 return payload.data??[];
}