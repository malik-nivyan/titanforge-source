import test from 'node:test';
import assert from 'node:assert/strict';
import { paymentPayload, requestForPayload, subscriptionLabel } from '../src/utils/business.js';
test('payment payload preserves decimal cents as a string',()=>{const result=paymentPayload({memberId:'42',amount:'12345678901234567.89',paymentDate:'2026-11-29',paymentMethod:'Cash',status:'Pending'});assert.equal(result.amount,'12345678901234567.89');assert.equal(result.memberId,42);assert.equal(result.status,'Pending');});
test('retry keeps its payment key until the payload changes',()=>{let count=0;const uuid=()=>String(++count);const first=requestForPayload(null,{amount:'1.00'},uuid);assert.equal(requestForPayload(first,{amount:'1.00'},uuid),first);assert.notEqual(requestForPayload(first,{amount:'1.01'},uuid).key,first.key);assert.equal(count,2);});
test('pending subscriptions are explicitly described as awaiting confirmation',()=>{assert.equal(subscriptionLabel('PendingPayment'),'Awaiting payment confirmation');assert.equal(subscriptionLabel('Active'),'Active');});
