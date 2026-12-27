import React, { useEffect, useState } from 'react';
import { PageHead, ErrorBox, Loading, Empty } from './ui.jsx';

export default function Analytics({api, routes}) {
  const [minutes,setMinutes]=useState('60');
  const [route,setRoute]=useState('');
  const [report,setReport]=useState(null);
  const [error,setError]=useState('');
  useEffect(()=>{
    let stopped=false, timer;
    const controller=new AbortController();
    setReport(null);
    setError('');
    async function refresh(){
      try{
        const params=new URLSearchParams({minutes,routeId:route});
        const result=await api('/api/analytics/summary?'+params,{signal:controller.signal});
        if(!stopped){setReport(result);setError('');}
      }catch(e){
        if(!stopped) setError(e.message);
      }finally{
        if(!stopped) timer=setTimeout(refresh,5000);
      }
    }
    refresh();
    return ()=>{stopped=true;controller.abort();clearTimeout(timer);};
  },[api,minutes,route]);
  return <>
    <PageHead title="API traffic" description="Matched requests for this organization. Refreshes every 5 seconds."/>
    <div className="d-flex flex-wrap gap-2">
      <select aria-label="Time range" className="form-select w-auto" value={minutes} onChange={e=>setMinutes(e.target.value)}>
        <option value="5">Last 5 minutes</option><option value="60">Last hour</option><option value="1440">Last 24 hours</option>
      </select>
      <select aria-label="Route" className="form-select w-auto" value={route} onChange={e=>setRoute(e.target.value)}>
        <option value="">All routes</option>
        {routes.map(r=><option key={r.id} value={r.routeId}>{r.name}</option>)}
      </select>
    </div>
    {error?<ErrorBox error={error}/>:!report?<Loading/>:<>
      <div className="stats-grid">
        {Object.entries({'Requests':report.total,'Replayed POSTs':report.replays,'Success (2xx)':report.success,'Errors (4xx/5xx)':report.errors,'Rate limited (429)':report.rateLimited,'Mean latency':report.averageMs+' ms'}).map(([name,value])=>
          <div key={name} className="panel p-3"><span className="stat-label">{name}</span><h2 className="mt-2">{value}</h2></div>)}
      </div>
      <div className="panel"><div className="panel-head"><h2>Requests by route and status</h2></div>
        {!report.total?<Empty title="No requests in this period" detail="Send a request through the gateway or choose a longer time range."/>:
          report.rows.map(r=><div key={r.route+'-'+r.code} className="px-4 pb-3">
            <div className="d-flex justify-content-between"><b>{r.route} · HTTP {r.code}</b><span>{r.count} requests</span></div>
            <progress className="w-100" style={{accentColor:r.code>=400?'#c55757':'#13765e'}} value={r.count} max={report.total}/>
          </div>)}
      </div>
    </>}
  </>;
}
