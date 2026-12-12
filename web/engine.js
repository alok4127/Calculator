/* Forma's browser demo uses a token parser, never eval(). */
(function(root){
'use strict';
const ops=['+','-','*','/','^','root','mod','logbase'];
const functions=['sin','cos','tan','asin','acos','atan','sinh','cosh','tanh','asinh','acosh','atanh','sqrt','cbrt','square','cube','recip','ln','log','exp','pow10','fact','abs','neg','percent','floor','ceil','round'];
const fmt=n=>{if(!Number.isFinite(n))throw Error('Invalid operation');return String(Number(n.toPrecision(15)));};
const symbols={'*':'×','/':'÷','-':'−',pi:'π',square:'²',cube:'³',fact:'!',percent:'%',neg:'±',sqrt:'√',cbrt:'³√',root:'ʸ√',recip:'⁻¹'};
function calculate(tokens,degrees=true){
 let i=0; const peek=()=>tokens[i]||'',take=t=>peek()===t?(i++,true):false;
 const angle=x=>degrees?x*Math.PI/180:x, inverse=x=>degrees?x*180/Math.PI:x;
 const tidy=x=>Math.abs(x)<1e-15?0:Math.abs(Math.abs(x)-1)<1e-15?Math.sign(x):x;
 const fn=(name,x)=>{switch(name){
 case 'sin':return tidy(Math.sin(angle(x)));case 'cos':return tidy(Math.cos(angle(x)));case 'tan':if(Math.abs(Math.cos(angle(x)))<1e-15)throw Error('Undefined tangent');return tidy(Math.tan(angle(x)));
 case 'asin':return inverse(Math.asin(x));case 'acos':return inverse(Math.acos(x));case 'atan':return inverse(Math.atan(x));
 case 'sinh':case 'cosh':case 'tanh':case 'asinh':case 'acosh':case 'atanh':case 'sqrt':case 'cbrt':case 'abs':case 'floor':case 'ceil':case 'exp':return Math[name](x);
 case 'square':return x*x;case 'cube':return x*x*x;case 'recip':return 1/x;case 'ln':return Math.log(x);case 'log':return Math.log10(x);case 'pow10':return 10**x;case 'neg':return -x;case 'percent':return x/100;case 'round':return Math.sign(x)*Math.round(Math.abs(x));
 case 'fact':if(!Number.isInteger(x)||x<0||x>170)throw Error('Invalid factorial');let f=1;for(let j=2;j<=x;j++)f*=j;return f;
 default:throw Error('Unknown function');}};
 const atom=()=>{let n;if(take('(')){n=sum();if(!take(')'))throw Error('Incomplete expression');}else if(take('pi'))n=Math.PI;else if(take('e'))n=Math.E;else{const t=peek();if(!/^-?(?:\d+\.?\d*|\.\d+)(?:[eE][+-]?\d+)?$/.test(t))throw Error('Incomplete expression');i++;n=Number(t);}while(functions.includes(peek()))n=fn(tokens[i++],n);if(!Number.isFinite(n))throw Error('Invalid operation');return n;};
 const power=()=>{const n=atom();if(take('^'))return n**power();if(take('root')){const d=power();if(!d)throw Error('Invalid root');return n<0&&Number.isInteger(d)&&Math.abs(d%2)===1?-((-n)**(1/d)):n**(1/d);}if(take('logbase')){const b=power();if(b<=0||b===1||n<=0)throw Error('Invalid base');return Math.log(n)/Math.log(b);}return n;};
 const product=()=>{let n=power();for(;;){if(take('*'))n*=power();else if(take('/'))n/=power();else if(take('mod'))n%=power();else return n;}};
 const sum=()=>{let n=product();for(;;){if(take('+'))n+=product();else if(take('-'))n-=product();else return n;}};
 const n=sum();if(i!==tokens.length||!Number.isFinite(n))throw Error('Invalid expression');return n;
}
class Scientific {
 constructor(){this.degrees=true;this.memory=0;this.clear();}
 clear(){this.tokens=[];this.result='0';this.entering=this.done=this.error=false;this.finished='';}
 last(){return this.tokens.at(-1)||'';} operand(){return this.tokens.length&&!ops.includes(this.last())&&this.last()!=='(';} add(t){this.tokens.push(t);} replace(t){this.tokens[this.tokens.length-1]=t;}
 expr(){return this.done||this.error?this.finished:this.tokens.map(t=>symbols[t]||t).join(' ');}
 load(v){this.clear();if(Number.isFinite(Number(v))){this.tokens=[v];this.result=v;this.done=true;}}
 preview(){if(!this.tokens.length)this.result='0';else if(this.entering)this.result=this.last();else try{this.result=fmt(calculate(this.tokens,this.degrees));}catch{}}
 press(k){if(k==='AC'){this.clear();return;}if(k==='MC'){this.memory=0;return;}if(['M+','M-','MS'].includes(k)){if(!this.error&&Number.isFinite(Number(this.result)))this.memory=k==='MS'?Number(this.result):this.memory+(k==='M+'?1:-1)*Number(this.result);return;}
 if(this.tokens.length>=256&&k!=='DEL'&&k!=='=')return;
 if(/^[0-9.]$/.test(k)){if(this.done||this.error)this.clear();if(!this.entering){if(this.operand())this.add('*');this.add(k==='.'?'0.':k);this.entering=true;}else{let s=this.last();if((k==='.'&&(s.includes('.')||/[eE]/.test(s)))||s.length>=23)return;this.replace(s==='0'&&k!=='.'?k:s+k);}}
 else if(['pi','e','MR','('].includes(k)){if(this.done||this.error)this.clear();if(this.operand())this.add('*');this.add(k==='MR'?fmt(this.memory):k);this.entering=false;}
 else if(this.error)return;
 else if(k==='DEL'){if(this.done){this.clear();return;}if(this.tokens.length){if(this.entering&&this.last().length>1){let t=this.last().slice(0,-1);this.replace(t==='-'?'0':t);}else{this.tokens.pop();this.entering=/^-?\d/.test(this.last());}}this.result='0';}
 else if(k==='EE'){if(this.entering&&!/[eE]/.test(this.last()))this.replace(this.last()+'E');else if(!this.operand()){this.add('1E');this.entering=true;}}
 else if(k==='+/-'&&this.entering&&this.last().includes('E')){const [a,b]=this.last().split('E');this.replace(a+'E'+(b.startsWith('-')?b.slice(1):'-'+b.replace(/^\+/,'')));}
 else if(k===')'){if(this.operand()&&this.tokens.filter(t=>t==='(').length>this.tokens.filter(t=>t===')').length){this.add(')');this.entering=false;}}
 else if(ops.includes(k)){this.done=false;if(this.entering&&this.last().endsWith('E')&&['+','-'].includes(k)){this.replace(this.last()+k);this.preview();return;}if(!this.tokens.length)this.add('0');if(ops.includes(this.last()))this.replace(k);else if(this.operand())this.add(k);this.entering=false;}
 else if(k==='='){if(!this.tokens.length||this.done)return;try{const expression=this.expr();this.result=fmt(calculate(this.tokens,this.degrees));this.finished=expression+' =';this.tokens=[this.result];this.done=true;this.entering=false;}catch{this.result='Error';this.finished='Invalid or incomplete expression';this.error=true;}return;}
 else{const f=k==='+/-'?'neg':k==='%'?'percent':k;if(functions.includes(f)){this.done=false;if(!this.operand())this.add('0');this.add(f);this.entering=false;}}
 this.preview();}
}
class Standard{
 constructor(){this.clear();}clear(){this.result='0';this.left=null;this.op='';this.fresh=true;this.error=false;this.repeat='';this.right=0;this.expression='';}expr(){return this.expression;}load(v){this.clear();if(Number.isFinite(Number(v)))this.result=v;}
 apply(a,b,k){return k==='+'?a+b:k==='-'?a-b:k==='*'?a*b:a/b;}
 press(k){if(k==='AC'){this.clear();return;}if(this.error){if(/^[0-9.]$/.test(k))this.clear();else return;}try{
 if(/^[0-9.]$/.test(k)){if(this.fresh){this.result='0';this.fresh=false;if(!this.op){this.expression='';this.repeat='';}}if(this.result.length>=17)return;if(k==='.'&&this.result.includes('.'))return;this.result=this.result==='0'&&k!=='.'?k:this.result+k;}
 else if(k==='DEL'){if(!this.fresh)this.result=this.result.slice(0,-1)||'0';if(this.result==='-')this.result='0';}
 else if(k==='+/-'||k==='%'){this.result=fmt(Number(this.result)*(k==='+/-'?-1:.01));this.fresh=false;this.repeat='';}
 else if(['+','-','*','/'].includes(k)){if(this.op&&!this.fresh)this.result=fmt(this.apply(this.left,Number(this.result),this.op));this.left=Number(this.result);this.op=k;this.fresh=true;this.repeat='';this.expression=this.result+' '+(symbols[k]||k);}
 else if(k==='='){let op=this.op||this.repeat;if(!op)return;let a=this.op?this.left:Number(this.result),b=this.op?Number(this.result):this.right;this.result=fmt(this.apply(a,b,op));this.expression=fmt(a)+' '+(symbols[op]||op)+' '+fmt(b)+' =';this.op='';this.repeat=op;this.right=b;this.fresh=true;}
 }catch{this.clear();this.error=true;this.result='Error';this.expression='Invalid operation or result';}}
}
const exported={Scientific,Standard,calculate,fmt};if(typeof module!=='undefined'&&module.exports)module.exports=exported;else root.Forma=exported;
})(typeof globalThis!=='undefined'?globalThis:this);

