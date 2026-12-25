<!-- Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn -->
<script setup>
import {computed, onMounted, reactive, ref} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import AdminShell from '../../components/AdminShell.vue'
import {access,identity} from '../../api/session.mjs'
import {actions,phases,needProof,txtAction,late,matchChanges,reviewData,fileRows} from '../../api/workflow.mjs'

const route=useRoute(),router=useRouter(),person=identity()?.user
const isReview=route.path==='/admin/reviews'
const records=ref([]),products=ref([]),loadErr=ref(''), busy=ref(false), feedback=ref('')
const detail=ref(null), drawer=ref(), form=reactive({}), action=ref(''), mode=ref(''), memo=ref(''), proof=ref('')
const blocked=ref(false), writing=ref(false), confirmClose=ref(false), page=ref(1)
const q=reactive({q:typeof route.query.q==='string'?route.query.q:'',phase:'',risk:route.query.risk==='高'?'高':'',active:route.query.active==='1',item:typeof route.query.product==='string'?route.query.product:'',late:false})
const today=()=>new Intl.DateTimeFormat('sv-SE',{timeZone:'Asia/Shanghai'}).format(new Date())
const scope=computed(()=>matchChanges(records.value,{...q,phase:''},today()))
const summaries=computed(()=>phases.map(phase=>({phase,count:scope.value.filter(x=>x.status===phase).length})))
const picked=computed(()=>matchChanges(records.value,q,today()))
const pages=computed(()=>Math.max(1,Math.ceil(picked.value.length/20)))
const current=computed(()=>picked.value.slice((page.value-1)*20,page.value*20))
const engineer=computed(()=>['ADMIN','PRODUCT_ENGINEER'].includes(person?.role))
const modeLabel=computed(()=>mode.value==='create'?'新增变更':mode.value==='edit'?'修订草稿':detail.value?.row.changeNo||'工程变更')
const readonly=computed(()=>writing.value||busy.value||blocked.value)
const message=ref('')
let generation=0

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function load(){
  const tag=++generation
  busy.value=true
  loadErr.value=''
  try{
    const [all,items]=await Promise.all([access('/plm/changes'),access('/plm/products')])
    if(tag!==generation)return
    records.value=all.slice().sort((a,b)=>a.status==='已关闭'&&b.status!=='已关闭'?1:
      b.status==='已关闭'&&a.status!=='已关闭'?-1:a.dueDate.localeCompare(b.dueDate)||b.id-a.id)
    products.value=items
    page.value=1
  }catch(e){loadErr.value=e.message;records.value=[];products.value=[]}
  finally{if(tag===generation)busy.value=false}
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function resetFilters(){
  Object.assign(q,{q:'',phase:'',item:'',risk:'',active:false,late:false})
  page.value=1
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function clearEditor(){
  action.value=memo.value=proof.value=message.value=''
  blocked.value=false
  confirmClose.value=false
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function start(old=null){
  if(!engineer.value)return
  clearEditor()
  mode.value=old?'edit':'create'
  if(!old)detail.value=null
  Object.assign(form,{title:'',productCode:q.item||'',owner:person.displayName,changeType:'设计变更',
    riskLevel:'中',dueDate:today(),reason:''})
  if(old)for(const key of Object.keys(form))form[key]=old[key]
  if(!drawer.value.open)drawer.value.showModal()
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function open(id){
  if(writing.value||busy.value)return
  clearEditor()
  mode.value='view'
  detail.value=null
  if(!drawer.value.open)drawer.value.showModal()
  busy.value=true
  try{
    const content=await access('/plm/changes/'+id)
    detail.value=content
  }catch(e){message.value=e.message}
  finally {busy.value=false}
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function save(){
  if(readonly.value)return
  writing.value=true
  message.value=''
  feedback.value=''
  const row=detail.value?.row
  let updated=null
  try{
    if(mode.value==='view'){
      if(!detail.value.actions.includes(action.value))throw Error('请选择当前可处理动作')
      if(!confirmClose.value)throw Error('请先核对操作和版本')
      const cmd=reviewData(row,action.value,memo.value,proof.value)
      updated=await access('/plm/changes/'+row.id+'/advance',{method:'PATCH',body:cmd})
    }else{
      const suffix=mode.value==='edit'?'/'+row.id+'?expectedRevision='+row.revision:''
      updated=await access('/plm/changes'+suffix,{method:suffix?'PUT':'POST',body:{...form}})
    }
  }catch(e){
    blocked.value=e.status===409||e.status===403||!e.status
    message.value=e.message
  }finally{writing.value=false}
  if(!updated)return
  feedback.value=updated.changeNo+' · '+updated.status+' · 版本 '+updated.revision
  drawer.value.close()
  if(mode.value!=='view')resetFilters()
  await load()
  if(!loadErr.value)await open(updated.id)
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function download(){
  if(!picked.value.length)return
  const element=document.createElement('a')
  element.href=URL.createObjectURL(new Blob([fileRows(picked.value)],{type:'text/csv;charset=utf-8'}))
  element.download='engineering-changes-'+today()+'.csv'
  element.click()
  setTimeout(()=>URL.revokeObjectURL(element.href),1700)
}
onMounted(async()=>{
  await load()
  const id=String(route.query.id||'')
  if(/^[1-9][0-9]{0,14}$/.test(id))await open(id)
})
</script>
<template>
  <AdminShell>
    <template #title>{{isReview?'技术评审':'工程变更'}}</template>
    <div class="gate-page">
      <div class="gate-tools"><h1>{{isReview?'技术评审':'工程变更'}}</h1>
        <button :disabled="busy" @click="load">刷新</button><button @click="download" :disabled="!picked.length||busy">导出筛选 CSV</button>
        <button v-if="engineer" class="gate-primary" @click="start()" :disabled="busy||!products.length">新建变更</button>
      </div>
      <p v-if="loadErr" role="alert">{{loadErr}}</p>
      <p v-if="feedback" role="status">{{feedback}}</p>
      <div class="gate-tabs">
        <button :class="{on:!q.phase}" @click="q.phase='';page=1">全部（{{scope.length}}）</button>
        <button v-for="val in summaries" :key="val.phase" :class="{on:q.phase===val.phase}" @click="q.phase=val.phase;page=1">{{val.phase}}（{{val.count}}）</button>
      </div>
      <section class="gate-sheet">
        <form class="gate-tools" @submit.prevent="page=1" @input="page=1" @change="page=1">
          <input type="search" placeholder="变更编号、标题、产品、负责人" v-model="q.q" maxlength="100" aria-label="变更搜索">
          <select aria-label="关联产品" v-model="q.item"><option value="">全部产品</option>
            <option v-for="product in products" :key="product.id" :value="product.productCode">{{product.productCode}} · {{product.productName}}</option>
          </select>
          <select v-model="q.risk" aria-label="风险等级"><option value="">全部风险</option><option>高</option><option>中</option><option>低</option></select>
          <label><input v-model="q.active" type="checkbox"> 未关闭</label>
          <label><input v-model="q.late" type="checkbox"> 逾期未关闭</label>
          <button type="button" @click="resetFilters">重置</button>
        </form>
        <div class="gate-scroll">
          <table><thead><tr><th>变更编号</th><th>标题</th><th>产品编码</th><th>类型</th><th>负责人</th><th>风险</th><th>到期日</th><th>阶段</th><th>处理</th></tr></thead>
            <tbody>
              <tr v-for="row in current" :key="row.id">
                <td><button class="gate-link" @click="open(row.id)">{{row.changeNo}}</button></td>
                <td>{{row.title}}</td>
                <td><router-link :to="{path:'/admin/products',query:{product:row.productCode}}">{{row.productCode}}</router-link></td>
                <td>{{row.changeType}}</td><td>{{row.owner}}</td>
                <td :class="{red:row.riskLevel==='高'}">{{row.riskLevel}}</td><td :class="{red:late(row,today())}">{{row.dueDate}}</td><td>{{row.status}}</td>
                <td><button class="gate-link" @click="open(row.id)">查看 / 处理</button></td>
              </tr>
              <tr v-if="!picked.length"><td colspan="9">{{busy?'加载中…':loadErr?'加载失败，请刷新':'无匹配变更'}}</td></tr>
            </tbody>
          </table>
        </div>
        <div class="gate-tools end"><span>共 {{picked.length}} 条　{{page}} / {{pages}}</span>
          <button @click="page--" :disabled="page===1">上一页</button>
          <button @click="page++" :disabled="page>=pages">下一页</button>
        </div>
      </section>
      <dialog ref="drawer" class="gate-dialog" aria-labelledby="gate-heading" @cancel="(writing||busy)&&$event.preventDefault()">
        <div class="gate-tools"><h2 id="gate-heading">{{modeLabel}}</h2>
          <button :disabled="writing||busy" @click="drawer.close()">关闭</button></div>
        <p v-if="busy">读取中…</p>
        <p v-if="message" role="alert">{{message}}</p>
        <button v-if="blocked" @click="drawer.close(); load()">关闭并刷新</button>
        <form v-if="mode!=='view'" @submit.prevent="save">
          <fieldset class="gate-fields" :disabled="readonly">
            <label class="full">变更标题<input required v-model.trim="form.title" maxlength="140"></label>
            <label class="full">关联产品<select required v-model="form.productCode" :disabled="mode==='edit'">
              <option disabled value="">请选择产品</option>
              <option v-for="p in products" :key="p.id" :value="p.productCode">{{p.productCode}} · {{p.productName}} · {{p.version}}</option>
            </select></label>
            <label>变更类型<input required v-model.trim="form.changeType" maxlength="20"></label>
            <label>责任人<input required v-model.trim="form.owner" maxlength="40"></label>
            <label>风险等级<select v-model="form.riskLevel" required><option>低</option><option>中</option><option>高</option></select></label>
            <label>完成期限<input type="date" required :min="today()" v-model="form.dueDate"></label>
            <label class="full">原因与影响<textarea rows="3" maxlength="300" v-model.trim="form.reason" required/></label>
            <button class="gate-primary" :disabled="readonly">保存草稿</button>
          </fieldset>
        </form>
        <template v-else-if="detail">
          <h3>{{detail.row.title}}</h3>
          <p>阶段 {{detail.row.status}} · 版本 {{detail.row.revision}} · {{detail.row.riskLevel}}风险 · {{detail.row.changeType}}</p>
          <p>{{detail.row.productCode}}　评审版本 {{detail.version||'未固定'}}　当前版本 {{detail.currentVersion||'未关联'}}</p>
          <p role="alert" v-if="detail.version && detail.row.status!=='已关闭' && detail.version!==detail.currentVersion">
            产品已换版，需退回草稿重新提交评审。</p>
          <p>责任人 {{detail.row.owner}} · 完成期限 {{detail.row.dueDate}} · 创建账号 {{detail.row.createdBy||'历史导入'}}</p>
          <p>原因：{{detail.row.reason}}</p>
          <div class="gate-tools">
            <button v-if="detail.actions.includes('EDIT')" :disabled="readonly" @click="start(detail.row)">修改草稿</button>
            <button v-for="key in detail.actions.filter(x=>x!=='EDIT')" :disabled="readonly"
              :key="key" @click="action=key;message=memo=proof='';confirmClose=false" :class="{chosen:action===key}">{{txtAction(key)}}</button>
            <button @click="router.push({path:'/admin/products',query:{product:detail.row.productCode}})">关联 BOM</button>
            <button @click="router.push({path:'/admin/documents',query:{product:detail.row.productCode}})">关联文档</button>
          </div>
          <p v-if="detail.row.status!=='已关闭' && !detail.actions.length">当前账号无此阶段的处理权限。</p>
          <form v-if="action" @submit.prevent="save">
            <fieldset class="gate-fields" :disabled="readonly">
              <label class="full">处理意见<input v-model="memo" required maxlength="300" autocomplete="off"></label>
              <label class="full">关联凭据编号{{needProof(action,detail.row.riskLevel)?'（必填）':'（选填）'}}
                <input v-model="proof" :required="needProof(action,detail.row.riskLevel)" maxlength="140" autocomplete="off">
              </label>
              <div class="full gate-tools"><label><input type="checkbox" v-model="confirmClose"> 已核对编号和处理意见</label>
                <button class="gate-primary" :disabled="!confirmClose||!memo.trim()||readonly">确认{{txtAction(action)}}</button>
              </div>
            </fieldset>
          </form>
          <h3>处理记录</h3>
          <p v-if="!detail.events.length">历史导入记录，暂无经办履历。</p>
          <p v-if="detail.events.length===100">仅显示最近 100 条。</p>
          <ol class="gate-events">
            <li v-for="event in detail.events" :key="event.id">
              <b>{{txtAction(event.action)}} · {{event.previousStatus||'新建'}} → {{event.newStatus}}</b>
              <p>{{event.displayName}}（{{event.actor}}） · {{event.actedAt.slice(0,19).replace('T',' ')}} · 版本 {{event.revision}}</p>
              <p v-if="event.productVersion">产品版本 {{event.productVersion}}</p>
              <p>{{event.opinion}} <span v-if="event.reference"> · 凭据 {{event.reference}}</span></p>
              <details><summary>查看当时的变更内容</summary><p>{{event.title}} · {{event.owner}} · {{event.riskLevel}}风险 · 截止 {{event.dueDate}}</p><p>{{event.reason}}</p></details>
            </li>
          </ol>
        </template>
      </dialog>
    </div>
  </AdminShell>
</template>
