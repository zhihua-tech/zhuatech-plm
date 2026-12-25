<!-- Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ -->
<script setup>
import {useRouter,useRoute} from 'vue-router'
import {computed, ref} from 'vue'
import {identity,roleText,signOut} from '../api/session.mjs'
import '../assets/approval.css'
const me=identity()?.user
const router=useRouter(), route=useRoute()
const search=ref('')
const links=[
  ['/admin/dashboard','产品总览','总'],['/admin/products','产品与 BOM','产'],
  ['/admin/documents','技术文档','文'],['/admin/changes','工程变更','变'],
  ['/admin/reviews','技术评审','审']
]
const profile=computed(()=>me?.displayName||me?.username||'')
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function leave(){signOut();router.replace('/login')}
</script>
<template>
  <div class="shell">
    <aside class="side">
      <div class="brand"><span>ZH</span><div><strong>知华 PLM</strong><small>产品数据中心</small></div></div>
      <section><p>研发协同</p><nav>
        <RouterLink v-for="item in links" :key="item[0]" :to="item[0]"><i>{{item[2]}}</i><span>{{item[1]}}</span></RouterLink>
      </nav></section>
      <div class="side-foot"><span>{{profile.slice(0,1)}}</span><div><b>{{profile}}</b><small>{{roleText[me?.role]}}</small></div></div>
    </aside>
    <main class="main">
      <header class="top">
        <div><small>产品数据中心</small><b><slot name="title"/></b></div>
        <form @submit.prevent="router.push({path:'/admin/changes',query:{q:search}})" class="gate-search">
          <input type="search" aria-label="搜索变更" v-model.trim="search" placeholder="查变更编号、标题或产品" maxlength="90">
          <button type="submit">查询</button></form>
        <button class="gate-signout" @click="leave">退出登录</button>
      </header>
      <section class="gate-mobile"><router-link v-for="item in links" :key="item[0]" :to="item[0]">{{item[1]}}</router-link></section>
      <section class="gate-container" :key="route.fullPath"><slot/></section>
    </main>
  </div>
</template>
