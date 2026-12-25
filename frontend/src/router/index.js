/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
import {createRouter,createWebHistory} from 'vue-router';
import LoginView from '../views/LoginView.vue';
import LifecycleDashboard from '../views/admin/LifecycleDashboard.vue';
import ProductBom from '../views/admin/ProductBom.vue';
import ChangeCenter from '../views/admin/ChangeCenter.vue';
import DocumentCenter from '../views/admin/DocumentCenter.vue';
import {identity} from "../api/session.mjs"
const router=createRouter({history:createWebHistory(),routes:[
  {path:'/',redirect:'/admin/dashboard'},
  {path:'/login',component:LoginView},
  {path:'/admin/dashboard',component:LifecycleDashboard},
  {path:'/admin/products',component:ProductBom},
  {path:'/admin/changes',component:ChangeCenter},
  {path:'/admin/documents',component:DocumentCenter},
  {path:'/engineer/workbench',redirect:'/admin/changes'},
  {path:'/admin/reviews',component:ChangeCenter}
]})

router.beforeEach(to=>{
  if(to.path==='/login')return true
  const person=identity()?.user
  if(!person)return {path:'/login',query:{next:to.fullPath}}
  return true
})
export default router
