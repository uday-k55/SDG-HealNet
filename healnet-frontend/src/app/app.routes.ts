import { Routes } from '@angular/router';
import { Contact } from './nav-page/contact/contact';
import { Home } from './nav-page/home/home';
import { Services } from './nav-page/services/services';
import { Doctors } from './nav-page/doctors/doctors';
import { Aboutus } from './nav-page/aboutus/aboutus';
import { Login } from './nav-page/login/login';
import { Register } from './nav-page/register/register';
import { Patient } from './dashboard/patient/patient';
import { Doctor } from './dashboard/doctor/doctor';
import { Admin } from './dashboard/admin/admin';
import { VideoConsultation } from './dashboard/video-consultation/video-consultation';
import { Chat } from './dashboard/chat/chat';
import { authGuard } from './guard/auth-guard';
import { PaymentGateway } from './dashboard/payment/payment';
import { OrderConfirmation } from './dashboard/order-confirmation/order-confirmation';

export const routes: Routes = [
    {path: '',component:Home},
    {path: 'services',component:Services},
    {path: 'doctors',component:Doctors},
    {path: 'about',component:Aboutus},
    {path: 'contact',component:Contact},
    {path: 'login',component:Login},
    {path: 'register',component:Register},
    {path: 'dashboard/patient', component: Patient, canActivate: [authGuard(['PATIENT'])]},
    {path: 'dashboard/doctor', component: Doctor, canActivate: [authGuard(['DOCTOR'])]},
    {path: 'dashboard/admin', component: Admin, canActivate: [authGuard(['ADMIN'])]},
    {path: 'video/:appointmentId', component: VideoConsultation, canActivate: [authGuard(['PATIENT', 'DOCTOR'])]},
    {path: 'chat/:prescriptionId', component: Chat, canActivate: [authGuard(['PATIENT', 'DOCTOR'])]},
    {path: 'payment/:appointmentId', component: PaymentGateway, canActivate: [authGuard(['PATIENT'])]},
    {path: 'order-confirmation/:appointmentId', component: OrderConfirmation, canActivate: [authGuard(['PATIENT'])]}
];
