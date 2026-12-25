/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
export const actions={SUBMIT:'提交评审',WITHDRAW:'撤回申请',APPROVE:'批准实施',RETURN:'退回草稿',
  IMPLEMENT:'提交验证',REWORK:'退回重审',VERIFY:'验证关闭',REJECT:'退回实施',EDIT:'修改草稿'}
export const phases=['草稿','评审中','待实施','验证中','已关闭']
export const needProof=(action,level)=>['IMPLEMENT','VERIFY'].includes(action)||(action==='APPROVE' && level==='高')
export const txtAction=v=>Object.hasOwn(actions,v)?actions[v]:v
export const late=(entry,today)=>entry.dueDate<today&&entry.status!=='已关闭'

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function matchChanges(records,filters,today) {
  const search=(filters.q||'').toLowerCase().trim()
  return records.filter(r=>
    (!filters.active||r.status!=='已关闭') &&
    (!filters.phase||filters.phase===r.status) &&
    (!filters.risk||filters.risk===r.riskLevel) &&
    (!filters.item||filters.item===r.productCode) &&
    (!filters.late||late(r,today)) &&
    (!search||[r.changeNo,r.title,r.productCode,r.owner,r.changeType].some(x=>x?.toLowerCase().includes(search)))
  )
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function reviewData(entry,action,note,proof) {
  if(!Object.hasOwn(actions,action)||action==='EDIT')throw Error('请选择处理动作')
  if(!Number.isSafeInteger(entry.revision)||entry.revision<0)throw Error('单据版本异常，请刷新')
  const opinion=note.trim(),reference=proof.trim()
  if(!opinion||opinion.length>300||/[\u0000-\u001f]/u.test(opinion))throw Error('请填写 1 至 300 字的单行意见')
  if(needProof(action,entry.riskLevel)&&!reference)throw Error('请填写关联凭据编号')
  if(reference.length>140||/[\u0000-\u001f]/u.test(reference))throw Error('凭据编号长度或格式不正确')
  return {action,opinion,reference,expectedRevision:entry.revision}
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function fileRows(items) {
  const head=['变更编号','变更标题','产品编码','负责人','类型','风险','到期日','阶段','版本','创建账号']
  const rows=items.map(c=>[c.changeNo,c.title,c.productCode,c.owner,c.changeType,c.riskLevel,c.dueDate,c.status,c.revision,c.createdBy])
  return '\uFEFF'+[head,...rows].map(row=>row.map(v=>{
    const source=String(v??'')
    return '"'+(/^[=+@-]/u.test(source.trimStart())||/^[\n\r\t]/.test(source)?"'":'')+source.replaceAll('"','""')+'"'
  }).join(',')).join('\r\n')+'\r\n'
}
