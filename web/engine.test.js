'use strict';
const assert=require('node:assert/strict');
const {Scientific,Standard}=require('./engine.js');
const cases=[['2 + 3 * 4 =','14'],['( 2 + 3 ) * 4 =','20'],['0 . 1 + 0 . 2 =','0.3'],['2 ^ 3 ^ 2 =','512'],['3 0 sin =','0.5'],['0 cos =','1'],['4 5 tan =','1'],['0 . 5 asin =','30'],['8 1 sqrt =','9'],['2 7 +/- cbrt =','-3'],['5 fact =','120'],['5 square =','25'],['5 cube =','125'],['4 recip =','0.25'],['1 0 0 0 log =','3'],['1 7 mod 5 =','2'],['2 7 root 3 =','3'],['2 7 +/- root 3 =','-3'],['8 logbase 2 =','3'],['2 EE 3 =','2000'],['2 EE - 3 =','0.002'],['3 . 7 floor =','3'],['3 . 5 round =','4'],['7 MS AC 3 M+ AC MR =','10'],['7 MS AC 3 M- AC MR =','4'],['1 / 0 =','Error'],['9 0 tan =','Error'],['5 . 5 fact =','Error'],['( 3 + 2 =','Error'],['1 / 0 = 9','9'],['1 2 3 DEL','12'],['2 + 3 = * 2 =','10']];
function run(C,keys){const e=new C();for(const k of keys.split(' '))e.press(k);return e.result;}
for(const [keys,expected] of cases)assert.equal(run(Scientific,keys),expected,keys);
for(const [keys,expected] of [['2 + 3 * 4 =','20'],['2 + 3 = =','8'],['0 . 1 + 0 . 2 =','0.3'],['1 / 0 =','Error'],['2 5 %','0.25'],['1 2 3 DEL','12']])assert.equal(run(Standard,keys),expected,keys);
const rad=new Scientific();rad.degrees=false;for(const k of ['pi','sin','='])rad.press(k);assert.equal(rad.result,'0');
console.log('39 browser engine checks passed.');
