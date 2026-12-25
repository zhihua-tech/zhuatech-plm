/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
import assert from 'node:assert/strict'
import test from 'node:test'
import {matchChanges,reviewData,needProof,fileRows,late,txtAction} from '../src/api/workflow.mjs'
import {identity,signIn,signOut,access} from '../src/api/session.mjs'

const today='2027-02-08'
const entry={revision:2,dueDate:'2027-02-07',title:'网关"芯片"',status:'评审中',riskLevel:'高',changeNo:'ECR-18',owner:'张工',productCode:'PRD-A'}
const finished={...entry,status:'已关闭'}
const items=[entry,finished,{...entry,riskLevel:'中',productCode:'PRD-B',dueDate:today}]

test('active high risk matches dashboard, closed never overdue',()=>{
  assert.deepEqual(matchChanges(items,{active:true,risk:'高'},today),[entry])
  assert.deepEqual(matchChanges(items,{late:true},today),[entry])
  assert.equal(late(finished,today),false)
  assert.deepEqual(matchChanges(items,{q:'prd-a',phase:'评审中',item:'PRD-A',risk:'中'},today),[])
  assert.deepEqual(matchChanges(items,{q:' 张工 ',risk:'中'},today),[items[2]])
})
test('evidence required for execution, closure and high risk',()=>{
  for(const op of ['IMPLEMENT','VERIFY','APPROVE']){
    assert.throws(()=>reviewData(entry,op,'通过','  '))
    assert.deepEqual(reviewData(entry,op,'  通过 ',' REF-7 '),{action:op,opinion:'通过',expectedRevision:2,reference:'REF-7'})
  }
  assert.equal(needProof('APPROVE','中'),false)
  assert.equal(txtAction('SUBMIT'),'提交评审')
})
test('malformed notes, stale versions and draft edits rejected',()=>{
  for(const note of ['','a'.repeat(301),'a\nb'])assert.throws(()=>reviewData(entry,'WITHDRAW',note,''))
  for(const revision of [-1,1.5,undefined])assert.throws(()=>reviewData({revision},'SUBMIT','ok',''))
  for(const op of ['EDIT','constructor','STAGE'])assert.throws(()=>reviewData(entry,op,'ok',''))
})
test('CSV contains only matching rows, preserves quotes and neutralises spreadsheet formulas',()=>{
  const csv=fileRows(matchChanges([{...entry,owner:' =FORMULA'},items[2]],{risk:'高'},today))
  assert.equal(csv[0],'\uFEFF')
  assert.ok(csv.includes('网关""芯片""')&&csv.includes("' =FORMULA")&&!csv.includes('PRD-B'))
})
test('signed session only persists after successful login; expired response clears it',async()=>{
  const map=new Map()
  globalThis.window=new EventTarget()
  globalThis.sessionStorage={getItem:k=>map.get(k),setItem:(k,v)=>map.set(k,v),removeItem:k=>map.delete(k)}
  let next=''
  globalThis.location={replace:p=>next=p}
  const who={username:'a',role:'PRODUCT_ENGINEER'}
  const previous=globalThis.fetch
  try{
    globalThis.fetch=async()=>Response.json({success:false,message:'登录失败'},{status:401})
    await assert.rejects(signIn('a','bad'))
    assert.equal(identity(),null)
    globalThis.fetch=async()=>Response.json({success:true,data:{token:'unit',user:who}})
    assert.deepEqual(await signIn('a','ok'),who)
    globalThis.fetch=async(path,opt)=>{
      assert.equal(path,'/api/plm/changes')
      assert.equal(opt.headers.Authorization,'Bearer unit')
      return Response.json({success:false},{status:401})
    }
    await assert.rejects(access('/plm/changes'))
    assert.equal(next,'/login')
    assert.equal(identity(),null)
  }finally{signOut();globalThis.fetch=previous}
})
