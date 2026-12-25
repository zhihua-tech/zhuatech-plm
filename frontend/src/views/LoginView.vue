<!-- Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ -->
<script setup>
import {ref} from 'vue'
import '../assets/approval.css'
import {useRoute,useRouter} from 'vue-router'
import {signIn} from '../api/session.mjs'
const user=ref(''), secret=ref(''), saving=ref(false), problem=ref('')
const route=useRoute(),router=useRouter()

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function submit(){
 if(saving.value)return
 problem.value=''
 saving.value=true
 try{
  const person=await signIn(user.value.trim(),secret.value)
  const target=String(route.query.next||'')
  const safe=router.resolve(target.startsWith('/admin/')?target:'/admin/dashboard')
  const initial=person.role==='REVIEWER'?'/admin/reviews':person.role==='PRODUCT_ENGINEER'?'/admin/changes':'/admin/dashboard'
  await router.replace(target.startsWith('/admin/')&&safe.matched.length?safe.fullPath:initial)
 }catch(e){problem.value=e.message}
 finally{saving.value=false;secret.value=''}
}
</script>
<template><div class="login"><section><div class="login-logo"><span>ZH</span><div><b>ZhuaTech PLM</b><small>产品生命周期管理系统</small></div></div><div class="login-copy"><h1>产品数据与工程变更</h1><p>产品档案　物料清单　技术文件　变更评审</p></div><footer>上海如静知华信息科技有限公司 · www.zhuatech.cn</footer></section><form @submit.prevent="submit"><p>欢迎使用</p><h2>登录产品数据中心</h2><label>账号<input v-model.trim="user" autocomplete="username" maxlength="40" required/></label><label>密码<input v-model="secret" autocomplete="current-password" type="password" required maxlength="512"/></label><p v-if="problem" role="alert">{{problem}}</p><button class="btn primary" :disabled="saving">{{saving?'登录中…':'登录系统'}}</button></form></div></template>
