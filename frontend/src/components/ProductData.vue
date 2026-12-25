<!-- Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn -->
<script setup>
import {computed,ref,onMounted,watch} from 'vue'
import {useRoute} from 'vue-router'
import AdminShell from './AdminShell.vue'
import {access} from '../api/session.mjs'
const route=useRoute()
const overview=route.path==='/admin/dashboard', docs=route.path==='/admin/documents'
const title=overview?'产品总览':docs?'技术文档':'产品与 BOM'
const rows=ref([]),selected=ref(String(route.query.product||'')),key=ref('')
const parts=ref([]),err=ref(''),loading=ref(false),billError=ref(''),busy=ref(false),metrics=ref([])
const released=ref(docs&&route.query.released==='1')
const shown=computed(()=>rows.value.filter(r=>(!released.value||r.status==='已发布')&&(!docs||!selected.value||r.productCode===selected.value)&&
  [r.productCode,r.productName,r.documentNo,r.title,r.model,r.owner,r.version,r.status,r.category,r.lifecycleStage]
    .some(x=>x?.toLowerCase().includes(key.value.toLowerCase()))))
const link=(page,product)=>({path:'/admin/'+page,query:{product}})
let order=0
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function reload(){
  loading.value=true
  err.value=''
  try{
    if(overview){
      const obj=await access('/plm/dashboard')
      metrics.value=[['产品',obj.productCount,'products'],['进行中',obj.activeChanges,'changes'],['高风险未关闭',obj.highRiskChanges,'reviews'],['已发布文档',obj.releasedDocuments,'documents']]
      rows.value=obj.urgentChanges
    }else rows.value=await access(docs?'/plm/documents':'/plm/products')
  }catch(e){err.value=e.message;rows.value=[]}
  finally{loading.value=false}
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function readBill(){
  const serial=++order
  parts.value=[]
  billError.value=''
  busy.value=false
  if(!selected.value||docs||overview)return
  busy.value=true
  try{
    const list=await access('/plm/bom/'+encodeURIComponent(selected.value))
    if(order===serial)parts.value=list
  }catch(e){if(order===serial)billError.value=e.message}
  finally{if(order===serial)busy.value=false}
}
watch(selected,readBill)
onMounted(()=>{reload();readBill()})
</script>
<template>
  <AdminShell>
    <template #title>{{title}}</template>
    <div class="gate-page">
      <div class="gate-tools"><h1>{{title}}</h1><button @click="reload();readBill()" :disabled="loading||busy">刷新</button></div>
      <p role="alert" v-if="err">{{err}}</p>
      <nav v-if="overview" class="gate-stats">
        <router-link v-for="[name,n,tab] in metrics" :key="name" :to="tab==='reviews'?{path:'/admin/reviews',query:{risk:'高',active:'1'}}:tab==='changes'?{path:'/admin/changes',query:{active:'1'}}:tab==='documents'?{path:'/admin/documents',query:{released:'1'}}:'/admin/'+tab">
          {{name}}<b>{{n}}</b>
        </router-link>
      </nav>
      <section class="gate-sheet">
        <form @submit.prevent class="gate-tools">
          <h2 v-if="overview">近期到期的变更</h2>
          <input v-if="!overview" v-model.trim="key" type="search" aria-label="筛选资料" placeholder="查编号、名称、版本或负责人" maxlength="100">
          <label v-if="docs"><input type="checkbox" v-model="released"> 仅已发布</label>
          <button v-if="selected" type="button" @click="selected=''">{{selected}}　×</button>
          <router-link v-if="overview" to="/admin/changes">全部变更</router-link>
        </form>
        <div class="gate-scroll">
          <table>
            <thead><tr v-if="overview"><th>变更编号</th><th>标题</th><th>产品</th><th>风险</th><th>状态</th><th>责任人</th><th>完成期限</th></tr>
            <tr v-else-if="docs"><th>文件编号</th><th>名称</th><th>类别</th><th>版本</th><th>归属产品</th><th>负责人</th><th>状态</th><th>关联</th></tr>
            <tr v-else><th>产品编码</th><th>产品名称</th><th>型号</th><th>版本</th><th>阶段</th><th>责任人</th><th>状态</th><th>关联</th></tr></thead>
            <tbody>
              <tr v-for="r in shown" :key="r.id" :class="{focusRow:r.productCode===selected}">
                <template v-if="overview">
                  <td><router-link :to="{path:'/admin/changes',query:{id:r.id}}">{{r.changeNo}}</router-link></td>
                  <td>{{r.title}}</td><td>{{r.productCode}}</td><td :class="{red:r.riskLevel==='高'}">{{r.riskLevel}}</td><td>{{r.status}}</td><td>{{r.owner}}</td><td>{{r.dueDate}}</td>
                </template>
                <template v-else>
                  <template v-if="docs"><td>{{r.documentNo}}</td><td>{{r.title}}</td><td>{{r.category}}</td><td>{{r.version}}</td><td><router-link :to="link('products',r.productCode)">{{r.productCode}}</router-link></td></template>
                  <template v-else><td><button class="gate-link" @click="selected=r.productCode">{{r.productCode}}</button></td>
                    <td>{{r.productName}}</td><td>{{r.model}}</td><td>{{r.version}}</td><td>{{r.lifecycleStage}}</td></template>
                  <td>{{r.owner}}</td><td>{{r.status}}</td><td>
                    <button class="gate-link" v-if="!docs" @click="selected=r.productCode">BOM</button>
                    <router-link v-if="!docs" :to="link('documents',r.productCode)">文档</router-link>
                    <router-link :to="link('changes',r.productCode)">变更</router-link></td>
                </template>
              </tr>
              <tr v-if="!shown.length"><td colspan="8">{{loading?'读取中…':err?'无法加载数据':'暂无匹配记录'}}</td></tr>
            </tbody>
          </table>
        </div>
      </section>
      <section class="gate-sheet" v-if="selected&&!overview&&!docs">
        <div class="gate-tools"><h2>{{selected}} · 物料清单</h2><router-link :to="link('changes',selected)">查询相关变更</router-link></div>
        <p role="alert" v-if="billError">{{billError}}</p>
        <div class="gate-scroll"><table>
          <thead><tr><th>层级</th><th>父件</th><th>子件编码</th><th>物料</th><th>用量</th><th>单位</th><th>生效条件</th></tr></thead>
          <tbody><tr v-for="r in parts" :key="r.id"><td>{{r.levelNo}}</td><td>{{r.parentPartNo||r.productCode}}</td><td>{{r.childPartNo}}</td><td>{{r.childPartName}}</td><td>{{r.quantity}}</td><td>{{r.unit}}</td><td>{{r.effectivity}}</td></tr>
            <tr v-if="!parts.length"><td colspan="7">{{busy?'加载中…':billError?'请重试':'暂无子件'}}</td></tr></tbody>
        </table></div>
      </section>
    </div>
  </AdminShell>
</template>
