/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
const storeName='plm-login-v2'
export const roleText={ADMIN:'系统管理员',PRODUCT_ENGINEER:'产品工程师',REVIEWER:'技术评审员'}
const sessionEvent='plm:access-changed'

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function identity(){
  try{
    const item=JSON.parse(sessionStorage.getItem(storeName)||'null')
    if(item?.token && item?.user?.username)return item
  }catch{}
  return null
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function signOut(){
  sessionStorage.removeItem(storeName)
  window.dispatchEvent(new Event(sessionEvent))
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export async function access(path,{method='GET',body,signal}={}){
  const start=identity()
  if(!start && path!=='/auth/login')throw new Error('请先登录')
  const aborter=new AbortController()
  const end=()=>aborter.abort()
  signal?.addEventListener('abort',end,{once:true})
  window.addEventListener(sessionEvent,end)
  const timeout=setTimeout(end,18000)
  try{
    const response=await fetch('/api'+path,{
      headers:{
        ...(body?{'Content-Type':'application/json'}:{}),
        ...(start?.token?{Authorization:'Bearer '+start.token}:{})
      },
      method,body:body?JSON.stringify(body):undefined,credentials:'omit',cache:'no-store',
      signal:aborter.signal,redirect:'error'
    })
    if(response.status===401 && path!=='/auth/login'){
      signOut()
      location.replace('/login')
      throw new Error('登录过期，请重新登录')
    }
    const result=await response.json().catch(()=>null)
    if(start?.token!==identity()?.token)throw Error('账号已变更')
    if(!response.ok||!result?.success){
      const e=new Error(result?.message || (path==='/auth/login'?'账号或密码错误':'请求失败：'+response.status))
      e.status=response.status
      throw e
    }
    return result.data
  }catch(e){
    if(e.name==='AbortError')throw Error('请求超时，请刷新后核对最新版本。')
    if(e instanceof TypeError)throw Error('服务连接失败，请核对网络或 API 转发。')
    throw e
  }finally{
    clearTimeout(timeout)
    window.removeEventListener(sessionEvent,end)
    signal?.removeEventListener('abort',end)
  }
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export async function signIn(username,password){
  signOut()
  const result=await access('/auth/login',{method:'POST',body:{username,password}})
  if(!result?.token || !result?.user?.username)throw Error('登录响应不完整')
  sessionStorage.setItem(storeName,JSON.stringify(result))
  return result.user
}
