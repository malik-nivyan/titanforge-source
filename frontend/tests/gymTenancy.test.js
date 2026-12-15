import test from 'node:test';import assert from 'node:assert/strict';
import{gymScopeHeader,resolveGymSelection}from'../src/utils/gymTenancy.js';
test('gym scope header accepts only positive numeric gym IDs',()=>{assert.equal(gymScopeHeader('4'),'4');for(const value of['','0','-1','1,2','1/../2','null',null])assert.equal(gymScopeHeader(value),null);});
test('a remembered gym is retained only if it remains assigned',()=>{const scope={enabled:true,selectedGymId:null,gyms:[{gymId:3},{gymId:7}]};assert.equal(resolveGymSelection(scope,'7'),7);assert.equal(resolveGymSelection(scope,'8'),null);assert.equal(resolveGymSelection(scope,'1,7'),null);});
test('single-gym staff select automatically and disabled mode has no selection',()=>{assert.equal(resolveGymSelection({enabled:true,gyms:[{gymId:9}]},null),9);assert.equal(resolveGymSelection({enabled:false,gyms:[{gymId:9}]},'9'),null);assert.equal(resolveGymSelection(null,'9'),null);});
