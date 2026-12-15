import {useEffect} from 'react';
import {useLocation} from 'react-router-dom';
export const routeTitle=path=>({
 '/':'Discover your next gym', '/gyms':'Find a gym', '/plans':'Membership plans',
 '/login':'Staff sign in', '/member-login':'Member sign in', '/signup':'Create your account',
 '/account':'Your member space', '/intelligence':'Offline fitness coach', '/admin':'Dashboard',
 '/admin/members':'Members', '/admin/payments':'Payments and balances',
 '/admin/memberships':'Membership packages', '/admin/trainers':'Trainers',
 '/admin/gym-tenancy':'Gym access', '/admin/gym-payments':'Gym payment management',
 '/admin/search':'Search'
}[path]||(path.startsWith('/gyms/')?'Gym details':path.startsWith('/checkin/')?'Gym check-in':'Page not found'));
export default function RouteAnnouncement(){
 const {pathname}=useLocation();const title=routeTitle(pathname);
 useEffect(()=>{document.title=title+' | TitanForge';},[title]);
 return <span className="tf-screen-reader" role="status" aria-live="polite" aria-atomic="true">{title}</span>;
}
