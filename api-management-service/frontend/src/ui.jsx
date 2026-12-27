import React, { useEffect, useRef, useState } from 'react';
import { ArrowUpRight, ShieldCheck, Shield, AlertTriangle, CheckCircle2, X, Search, RefreshCw, Inbox, LoaderCircle, ChevronLeft, ChevronRight, Network, ArrowRight, Eye, EyeOff, KeyRound, UserRound, Layers3, Workflow, Activity } from 'lucide-react';

export const initials = s => (s||'GK').split(/[\s_.-]+/).map(x=>x[0]).join('').slice(0,2).toUpperCase();
export const roleName = role => role==='PLATFORM_ADMIN'?'Platform administrator':'Tenant administrator';
export const date = (value,time=false) => {
  if(!value || Number.isNaN(new Date(value).getTime())) return '—';
  return new Intl.DateTimeFormat(undefined,{year:'numeric',month:'short',day:'numeric',...(time?{hour:'2-digit',minute:'2-digit'}:{})}).format(new Date(value));
};
export function Logo({large=false}) {
  return <div className={'brand '+(large?'brand-large':'')}><span className="brand-symbol"><ShieldCheck strokeWidth={2.5} size={large?28:23}/></span><span>Gate<span className="brand-accent">Keeper</span><small>API CONTROL PLANE</small></span></div>;
}
export function Status({value}) {
  const lower = String(value||'unknown').toLowerCase();
  const color = ['active','success','enabled'].includes(lower)?'green':['pending'].includes(lower)?'amber':['suspended','failed','failure','error','denied'].includes(lower)?'red':'neutral';
  return <span className={'status-pill '+color}><i/>{String(value||'Unknown').replaceAll('_',' ')}</span>;
}
export function Btn({icon:Icon,children,variant='outline',busy=false,disabled=false,...props}) {
  return <button type="button" className={'btn gk-btn '+(variant==='primary'?'btn-primary':variant==='danger'?'btn-outline-danger':'btn-outline-secondary')} disabled={disabled||busy} {...props}>{busy?<LoaderCircle className="spin" size={17}/>:Icon&&<Icon size={17}/>} {children}</button>;
}
export function IconBtn({icon:Icon,label,...props}) {
  return <button type="button" className="icon-btn" title={label} aria-label={label} {...props}><Icon size={18}/></button>;
}
export function Empty({title='Nothing found',detail='Try adjusting your search or filters.',icon:Icon=Inbox,action}) {
  return <div className="empty-state"><span className="empty-icon"><Icon size={28}/></span><h3>{title}</h3><p>{detail}</p>{action}</div>;
}
export function Loading({text='Loading control plane…'}) {
  return <div className="loading-box"><LoaderCircle className="spin" size={27}/><span>{text}</span></div>;
}
export function ErrorBox({error,onRetry}) {
  return <div className="error-box" role="alert"><AlertTriangle size={23}/><div><strong>Could not complete the request</strong><p>{error}</p></div>{onRetry&&<Btn icon={RefreshCw} onClick={onRetry}>Retry</Btn>}</div>;
}
export function PageHead({title,description,action}) {
  return <div className="page-heading"><div><h1>{title}</h1><p>{description}</p></div>{action&&<div className="heading-actions">{action}</div>}</div>;
}
export function Stat({label,value,detail,icon:Icon,tone='green',onClick}) {
  return <button className="stat-card" type="button" onClick={onClick}><div className="stat-top"><span className={'stat-icon '+tone}><Icon size={21}/></span><ArrowUpRight size={18} className="stat-arrow"/></div><span className="stat-label">{label}</span><strong>{value}</strong><small>{detail}</small></button>;
}
export function Distribution({items,total,title}) {
  let current=0;
  const gradient=total?items.filter(x=>x.value>0).map(x=>{let start=current;current+=100*x.value/total;return x.color+' '+start+'% '+current+'%';}).join(','):'#e5e9e8 0% 100%';
  return <div className="panel distribution"><div className="panel-head"><h2>{title}</h2><span className="subtle">Live configuration</span></div><div className="distribution-content"><div className="donut" role="img" aria-label={items.map(x=>x.label+': '+x.value).join(', ')} style={{background:'conic-gradient('+gradient+')'}}><div><strong>{total}</strong><small>Total</small></div></div><div className="legend">{items.map(x=><div key={x.label}><span><i style={{background:x.color}}/>{x.label}</span><b>{x.value}</b></div>)}</div></div></div>;
}
export function DataTable({columns,rows,renderRow,search,placeholder='Search…',filterOptions,refresh,onCreate,emptyTitle,emptyDetail}) {
  const [query,setQuery]=useState(''),[filter,setFilter]=useState('ALL'),[page,setPage]=useState(1);
  const filtered=rows.filter(first=>search(first,query.trim().toLowerCase())&&(!filterOptions||filter==='ALL'||filterOptions.match(first,filter)));
  const size=8,max=Math.max(1,Math.ceil(filtered.length/size)), actual=Math.min(page,max);
  return <div className="panel table-panel"><div className="table-toolbar"><div className="search-control"><Search size={18}/><input className="form-control" aria-label="Search records" placeholder={placeholder} value={query} onChange={e=>{setQuery(e.target.value);setPage(1)}}/>{query&&<IconBtn label="Clear search" icon={X} onClick={()=>{setQuery('');setPage(1)}}/>}</div>{filterOptions&&<select className="form-select filter-select" aria-label="Filter by status" value={filter} onChange={e=>{setFilter(e.target.value);setPage(1)}}>{['ALL',...filterOptions.values].map(v=><option key={v} value={v}>{v==='ALL'?'All statuses':v.replaceAll('_',' ')}</option>)}</select>}<div className="table-toolbar-end"><span className="record-count">{filtered.length} of {rows.length} records</span>{refresh&&<Btn icon={RefreshCw} onClick={refresh}>Refresh</Btn>}</div></div>
    {filtered.length?<div className="table-responsive"><table className="table gk-table align-middle mb-0"><thead><tr>{columns.map(c=><th key={c} scope="col">{c}</th>)}</tr></thead><tbody>{filtered.slice((actual-1)*size,actual*size).map(renderRow)}</tbody></table></div>:<Empty title={rows.length?'No matching records':emptyTitle} detail={rows.length?'Change your search or status filter.':emptyDetail} action={!rows.length&&onCreate}/>}
    <div className="table-footer"><span>{filtered.length?('Showing '+((actual-1)*size+1)+'–'+Math.min(actual*size,filtered.length)+' of '+filtered.length):'0 records'}</span><div className="pagination-controls"><IconBtn icon={ChevronLeft} label="Previous page" disabled={actual===1} onClick={()=>setPage(actual-1)}/><span>Page {actual} of {max}</span><IconBtn icon={ChevronRight} label="Next page" disabled={actual===max} onClick={()=>setPage(actual+1)}/></div></div></div>;
}
export function Dialog({title,subtitle,wide=false,close,children}) {
  const ref=useRef(null);
  useEffect(()=>{const el=ref.current;el.showModal();return()=>{if(el.open)el.close()}},[]);
  return <dialog ref={ref} className={'gk-dialog '+(wide?'dialog-wide':'')} onCancel={e=>{e.preventDefault();close()}} onClick={e=>{if(e.target===ref.current)close()}}><div className="dialog-shell"><div className="dialog-header"><div><h2>{title}</h2>{subtitle&&<p>{subtitle}</p>}</div><IconBtn icon={X} label="Close dialog" onClick={close}/></div>{children}</div></dialog>;
}
export function Field({label,hint,children}) {
  return <label className="field-label"><span>{label}</span>{children}{hint&&<small>{hint}</small>}</label>;
}
export function Switch({label,hint,checked,onChange}) {
  return <label className="switch-field"><div><strong>{label}</strong><small>{hint}</small></div><input className="form-check-input" type="checkbox" role="switch" checked={checked} onChange={e=>onChange(e.target.checked)}/></label>;
}
export function Login({onLogin,error,busy}) {
  const [username,setUsername]=useState(''),[password,setPassword]=useState(''),[show,setShow]=useState(false);
  return <main className="login-screen"><section className="login-visual"><Logo large/><div className="visual-copy"><span className="visual-kicker"><i/> GATEWAY MANAGEMENT</span><h1>One control plane.<br/><em>Every tenant<br/>in its lane.</em></h1><p>Provision organizations, configure gateway routes and keep every tenant boundary explicit.</p>
  <div className="architecture"><div className="architecture-node"><Layers3 size={22}/><div><b>Manage</b><span>Control plane</span></div></div><ArrowRight size={20}/><div className="architecture-node"><Workflow size={22}/><div><b>Route</b><span>Data plane</span></div></div><ArrowRight size={20}/><div className="architecture-node"><Activity size={22}/><div><b>Observe</b><span>Analytics</span></div></div></div></div><div className="login-visual-footer"><Shield size={17}/> Spring Boot API Gateway <span>·</span> Multi-tenant architecture</div></section>
  <section className="login-panel"><div className="mobile-brand"><Logo/></div><div className="login-form-wrap"><div className="login-tag"><KeyRound size={15}/> CONTROL PLANE ACCESS</div><h2>Welcome back.</h2><p className="login-intro">Sign in with your management account.</p><form onSubmit={e=>{e.preventDefault();onLogin(username.trim(),password)}} className="login-form"><Field label="Username"><div className="input-with-icon"><UserRound size={19}/><input className="form-control" autoComplete="username" placeholder="platform-admin" required value={username} onChange={e=>setUsername(e.target.value)}/></div></Field><Field label="Password"><div className="input-with-icon"><KeyRound size={19}/><input className="form-control" autoComplete="current-password" type={show?'text':'password'} placeholder="Enter your password" required value={password} onChange={e=>setPassword(e.target.value)}/><IconBtn icon={show?EyeOff:Eye} label={show?'Hide password':'Show password'} onClick={()=>setShow(!show)}/></div></Field>{error&&<div className="login-error" role="alert"><AlertTriangle size={18}/>{error}</div>}<Btn variant="primary" type="submit" busy={busy}>Sign in <ArrowRight size={19}/></Btn></form>
  </div><p className="login-foot"><ShieldCheck size={15}/> JWT-authenticated management access</p></section></main>;
}
