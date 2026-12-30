const {readFileSync}=require("node:fs");
const {resolve}=require("node:path");
const vm=require("node:vm");
const assert=require("node:assert/strict");
const views=["arcade","game","pulse","circuit","themes"];
const elements=new Map();
function element(id=""){
 const classes=new Set(views.includes(id)?["hidden"]:[]);
 return {id,children:[],style:{},dataset:{},disabled:false,textContent:"",value:"easy",
 classList:{toggle(name,on){if(on)classes.add(name);else classes.delete(name)},contains:n=>classes.has(n)},
 setAttribute(){},append(...items){this.children.push(...items)},getClientRects(){return [1]},focus(){},matches(){return false}};
}
function get(id){if(!elements.has(id))elements.set(id,element(id));return elements.get(id)}
views.forEach(get);
const timers=new Map(); let serial=0;
const document={hidden:false,getElementById:get,createElement:()=>element(),createTextNode:text=>({textContent:text}),
 querySelectorAll:selector=>selector===".view"?views.map(get):[],addEventListener(){}};
const context=vm.createContext({document,window:{scrollTo(){}},localStorage:{getItem(){return null},setItem(){}},
 setTimeout:fn=>{timers.set(++serial,fn);return serial},clearTimeout:id=>timers.delete(id),
 setInterval:fn=>{timers.set(++serial,fn);return serial},clearInterval:id=>timers.delete(id)});
vm.runInContext(readFileSync(resolve(__dirname,"../../../shared/arcade/arcade.js"),"utf8"),context);
assert.equal(get("arcade").classList.contains("hidden"),false,"The game menu must appear at launch");
assert.equal(views.filter(id=>!get(id).classList.contains("hidden")).length,1);
vm.runInContext('show("game");startGame()',context);
assert.equal(get("gameGrid").children.filter(b=>!b.disabled).length,12);
context.window.zeeSuspend();
assert.equal(get("gameGrid").children.every(b=>b.disabled),true,"Suspension must disable reaction game");
assert.equal(timers.size,0,"Suspension must cancel timers");
vm.runInContext('show("pulse");nextPulse()',context);
assert.ok(timers.size>0);
context.window.zeeSuspend();
assert.equal(timers.size,0,"Suspension must cancel memory sequence");
vm.runInContext('show("circuit");startCircuit()',context);
assert.equal(get("circuitBoard").children.filter(b=>!b.disabled).length,16);
assert.equal(context.window.zeeBack(),true);
assert.equal(get("circuitBoard").children.every(b=>b.disabled),true);
assert.equal(get("arcade").classList.contains("hidden"),false);
assert.equal(context.window.zeeBack(),false,"Back from menu should exit to host");
document.hidden=true;
vm.runInContext('show("game");startGame()',context);
assert.equal(timers.size,0,"Hidden games must not start");
console.log("PASS: startup, three game lifecycles, suspension, Back navigation and hidden-start checks");
