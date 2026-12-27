import test from 'node:test';
import assert from 'node:assert/strict';
import { BASE, request } from '../src/api.js';

test('login payload and public request do not leak Authorization', async () => {
  const old = globalThis.fetch;
  try {
    globalThis.fetch = async (path,opts) => {
      assert.equal(path,BASE.login); assert.equal(opts.method,'POST');
      assert.deepEqual(JSON.parse(opts.body),{username:'example',password:'example-password'});
      assert.equal(opts.headers.Authorization,undefined); assert.ok(opts.headers['X-Correlation-ID']);
      return Response.json({role:'TENANT_ADMIN',token:'test-token',organizationId:1});
    };
    const data=await request(BASE.login,{method:'POST',body:{username:'example',password:'example-password'},publicRequest:true},'old-token');
    assert.equal(data.role,'TENANT_ADMIN');
  } finally {globalThis.fetch=old;}
});
test('authenticated mutation retains method, JSON and correlation ID', async () => {
  const old=globalThis.fetch;
  try {
    globalThis.fetch=async(path,opts)=>{
      assert.equal(path,BASE.routes+'/9/status');assert.equal(opts.method,'PATCH');
      assert.equal(opts.headers.Authorization,'Bearer sample-token');
      assert.equal(opts.headers['Content-Type'],'application/json');assert.ok(opts.headers['X-Correlation-ID']);
      assert.deepEqual(JSON.parse(opts.body),{active:true});
      return new Response(null,{status:204});
    };
    assert.equal(await request(BASE.routes+'/9/status',{method:'PATCH',body:{active:true}},'sample-token'),null);
  }finally{globalThis.fetch=old}
});
test('API errors, absent admin, expired session',async()=>{
  const old=globalThis.fetch;
  try{
    globalThis.fetch=async()=>Response.json({message:'Validation failed',errors:{slug:'Invalid slug'}},{status:400});
    await assert.rejects(request(BASE.organizations),/slug: Invalid slug/);
    globalThis.fetch=async()=>new Response(null,{status:404});
    assert.equal(await request(BASE.organizations+'/1/tenant-admin',{allow404:true}),null);
    globalThis.fetch=async()=>new Response(null,{status:401});
    let expired=false; await assert.rejects(request(BASE.routes,{},'token',()=>expired=true),/session expired/i);assert.equal(expired,true);
  }finally{globalThis.fetch=old}
});
