"use strict";const $=id=>document.getElementById(id);let current="arcade",moving=false;
let gameActive=false,gameTarget=-1,gameScore=0,gameDeadline=0,gameTimer=null,gameBest=0;
try{const saved=Number(localStorage.getItem("zeestudios-reflex-best"));if(Number.isSafeInteger(saved)&&saved>=0)gameBest=saved;}catch{}
const cells=[];
for(let i=0;i<12;i++){const b=document.createElement("button");b.className="gamecell";b.textContent="·";b.type="button";b.disabled=true;b.setAttribute("aria-label","Tile "+(i+1));b.onclick=()=>hitGame(i);$("gameGrid").append(b);cells.push(b);}
$("gameBest").textContent=gameBest;
function recordBest(){if(gameScore>gameBest){gameBest=gameScore;$("gameBest").textContent=gameBest;try{localStorage.setItem("zeestudios-reflex-best",String(gameBest));}catch{}}}
function paintGame(){cells.forEach((b,i)=>{b.disabled=!gameActive;b.classList.toggle("target",gameActive&&i===gameTarget);b.textContent=gameActive&&i===gameTarget?"✦":"·";b.setAttribute("aria-label","Tile "+(i+1)+(gameActive&&i===gameTarget?", target":""));});}
function updateTime(remaining){const sec=Math.max(0,Math.ceil(remaining/1000));$("gameTime").textContent=sec;$("gameBarFill").style.width=Math.max(0,Math.min(100,remaining/300))+"%";$("gameProgress").setAttribute("aria-valuenow",String(sec));}
function stopGame(message){if(gameTimer!==null){clearInterval(gameTimer);gameTimer=null;}if(!gameActive)return;gameActive=false;gameTarget=-1;recordBest();paintGame();$("gameStart").textContent="Play again";$("gameMessage").textContent=message+" Score: "+gameScore+".";}
function nextTarget(){const old=gameTarget;let n=Math.floor(Math.random()*(cells.length-1));if(old<0)n=Math.floor(Math.random()*cells.length);else if(n>=old)n++;gameTarget=n;paintGame();}
function startGame(){if(moving||current!=="game"||document.hidden)return;stopGame("Round restarted.");gameActive=true;gameScore=0;gameTarget=-1;gameDeadline=Date.now()+30000;$("gameScore").textContent="0";$("gameStart").textContent="Restart";$("gameMessage").textContent="Go! Select the glowing tile.";updateTime(30000);nextTarget();gameTimer=setInterval(()=>{const left=gameDeadline-Date.now();if(moving||current!=="game"||document.hidden){stopGame("Game stopped.");return;}updateTime(left);if(left<=0)stopGame("Time up!");},100);}
function hitGame(i){if(!gameActive||moving||current!=="game"||document.hidden)return;if(Date.now()>=gameDeadline){updateTime(0);stopGame("Time up!");return;}if(i===gameTarget){gameScore++;nextTarget();}else gameScore=Math.max(0,gameScore-1);$("gameScore").textContent=gameScore;recordBest();}
$("gameStart").onclick=startGame;

function gameAllowed(view){return !moving&&current===view&&!document.hidden;}
function readBest(key){try{const raw=localStorage.getItem(key);if(raw===null)return null;const n=Number(raw);return Number.isSafeInteger(n)&&n>=0?n:null;}catch{return null;}}
function saveBest(key,n){try{localStorage.setItem(key,String(n));}catch{}}
const pulseSymbols=[["●","Circle"],["◆","Diamond"],["▲","Triangle"],["✦","Star"]];
const pulseKey="zeestudios-pulse-best";
let pulseBest=readBest(pulseKey)||0,pulsePattern=[],pulseIndex=0,pulsePhase="idle",pulseTimer=null;
const pulsePads=pulseSymbols.map(([symbol,name],i)=>{
 const b=document.createElement("button");b.type="button";b.className="pulse-pad";b.dataset.tone=i;
 const icon=document.createElement("span");icon.textContent=symbol;icon.setAttribute("aria-hidden","true");b.append(icon,document.createTextNode(name));
 b.setAttribute("aria-label",name);b.disabled=true;b.onclick=()=>answerPulse(i);$("pulsePads").append(b);return b;
});
$("pulseBest").textContent=pulseBest;
function pulseStage(text,tone){$("pulseStage").textContent=text;if(tone===undefined)delete $("pulseStage").dataset.tone;else $("pulseStage").dataset.tone=tone;}
function enablePulse(enabled){pulsePads.forEach(b=>b.disabled=!enabled);}
function clearPulseTimer(){if(pulseTimer!==null)clearTimeout(pulseTimer);pulseTimer=null;}
function stopPulse(message){clearPulseTimer();if(pulsePhase==="idle")return;pulsePhase="idle";enablePulse(false);$("pulseStart").textContent="Start game";pulseStage("Ready");$("pulseMessage").textContent=message;}
function playPulseStep(i){
 if(!gameAllowed("pulse")||pulsePhase!=="preview"){stopPulse("Game stopped.");return;}
 if(i===pulsePattern.length){pulseTimer=null;pulsePhase="answer";pulseStage("Your turn");enablePulse(true);$("pulseMessage").textContent="Repeat the sequence.";return;}
 const tone=pulsePattern[i];pulseStage(pulseSymbols[tone].join(" "),tone);
 pulseTimer=setTimeout(()=>{if(!gameAllowed("pulse")){stopPulse("Game stopped.");return;}pulseStage("·");pulseTimer=setTimeout(()=>playPulseStep(i+1),300);},750);
}
function nextPulse(){
 if(!gameAllowed("pulse"))return;
 if(pulsePhase!=="between")pulsePattern=[];
 clearPulseTimer();pulsePattern.push(Math.floor(Math.random()*pulseSymbols.length));pulseIndex=0;pulsePhase="preview";enablePulse(false);
 $("pulseRound").textContent=pulsePattern.length;$("pulseProgress").textContent="0 / "+pulsePattern.length;$("pulseStart").textContent="Restart";
 $("pulseMessage").textContent="Watch the pattern.";pulseStage("Get ready");pulseTimer=setTimeout(()=>playPulseStep(0),700);
}
function answerPulse(i){
 if(!gameAllowed("pulse")||pulsePhase!=="answer")return;
 if(i!==pulsePattern[pulseIndex]){pulsePhase="idle";enablePulse(false);pulseStage("Try again");$("pulseMessage").textContent="Wrong symbol. You completed "+(pulsePattern.length-1)+" rounds.";$("pulseStart").textContent="Play again";return;}
 pulseIndex++;$("pulseProgress").textContent=pulseIndex+" / "+pulsePattern.length;
 if(pulseIndex===pulsePattern.length){pulsePhase="between";enablePulse(false);pulseStage("Round complete!");$("pulseMessage").textContent="Ready for the next round?";$("pulseStart").textContent="Next round";if(pulsePattern.length>pulseBest){pulseBest=pulsePattern.length;$("pulseBest").textContent=pulseBest;saveBest(pulseKey,pulseBest);}}
 else pulseStage("Correct · "+pulseIndex+" / "+pulsePattern.length);
}
$("pulseStart").onclick=nextPulse;
const circuitLevels={easy:3,medium:6,hard:9};
const circuitCells=[];let circuitActive=false,circuitMask=0,circuitMoves=0,circuitDifficulty="easy";
function circuitToggle(i){const r=Math.floor(i/4),c=i%4;let mask=1<<i;if(r>0)mask|=1<<(i-4);if(r<3)mask|=1<<(i+4);if(c>0)mask|=1<<(i-1);if(c<3)mask|=1<<(i+1);return mask;}
const circuitMasks=Array.from({length:16},(_,i)=>circuitToggle(i));
function circuitCount(mask){let n=0;for(let i=0;i<16;i++)if(mask&(1<<i))n++;return n;}
function circuitScramble(level){const order=Array.from({length:16},(_,i)=>i);let mask=65535;for(let i=0;i<circuitLevels[level];i++){const j=i+Math.floor(Math.random()*(16-i));[order[i],order[j]]=[order[j],order[i]];mask^=circuitMasks[order[i]];}return mask===65535?mask^circuitMasks[order[0]]:mask;}
function circuitKey(level){return "zeestudios-circuit-best-"+level;}
function circuitShowBest(level){$("circuitBest").textContent=readBest(circuitKey(level))??"–";}
function paintCircuit(){circuitCells.forEach((b,i)=>{const on=!!(circuitMask&(1<<i));b.classList.toggle("on",on);b.textContent=on?"●":"○";b.setAttribute("aria-pressed",String(on));b.setAttribute("aria-label","Row "+(Math.floor(i/4)+1)+", column "+(i%4+1)+", "+(on?"on":"off"));b.disabled=!circuitActive;});$("circuitMoves").textContent=circuitMoves;$("circuitLit").textContent=circuitCount(circuitMask)+" / 16";}
for(let i=0;i<16;i++){const b=document.createElement("button");b.type="button";b.className="circuit-cell";b.onclick=()=>hitCircuit(i);$("circuitBoard").append(b);circuitCells.push(b);}
paintCircuit();circuitShowBest("easy");
function startCircuit(){if(!gameAllowed("circuit"))return;const level=$("circuitLevel").value;if(!Object.hasOwn(circuitLevels,level))return;circuitDifficulty=level;circuitMask=circuitScramble(level);circuitMoves=0;circuitActive=true;paintCircuit();circuitShowBest(level);$("circuitMessage").textContent="Light up the entire grid.";}
function stopCircuit(message){if(!circuitActive)return;circuitActive=false;paintCircuit();$("circuitMessage").textContent=message;}
function hitCircuit(i){if(!gameAllowed("circuit")||!circuitActive)return;circuitMask^=circuitMasks[i];circuitMoves++;
 if(circuitMask===65535){circuitActive=false;const key=circuitKey(circuitDifficulty),best=readBest(key);if(best===null||circuitMoves<best){saveBest(key,circuitMoves);$("circuitBest").textContent=circuitMoves;}$("circuitMessage").textContent="Circuit complete in "+circuitMoves+" moves!";}
 paintCircuit();
}
$("circuitStart").onclick=startCircuit;
$("circuitLevel").onchange=()=>{stopCircuit("Difficulty changed. Start a new puzzle.");circuitShowBest($("circuitLevel").value);};

function stopAll(){stopGame("Game stopped.");stopPulse("Game stopped.");stopCircuit("Puzzle stopped.");}
function show(name){if(!["arcade","game","pulse","circuit","themes"].includes(name))return;stopAll();current=name;document.querySelectorAll(".view").forEach(e=>e.classList.toggle("hidden",e.id!==name));window.scrollTo(0,0);}
document.querySelectorAll("[data-view]").forEach(b=>b.onclick=()=>show(b.dataset.view));
document.addEventListener("visibilitychange",()=>{if(document.hidden)stopAll();});
window.zeeSuspend=stopAll;
document.addEventListener("keydown",e=>{if(e.altKey||e.ctrlKey||e.metaKey||e.target.matches("select,input,textarea"))return;const all=[...document.querySelectorAll("#"+current+" button:not(:disabled),#"+current+" select:not(:disabled)")].filter(x=>x.getClientRects().length);if(!all.length)return;if(["ArrowLeft","ArrowRight","ArrowUp","ArrowDown"].includes(e.key)){e.preventDefault();const i=all.indexOf(document.activeElement),step=["ArrowLeft","ArrowUp"].includes(e.key)?-1:1;all[i<0?(step>0?0:all.length-1):(i+step+all.length)%all.length].focus();}else if(e.key==="Escape"&&current!=="arcade"){e.preventDefault();show("arcade");}});
window.zeeBack=()=>{if(current==="arcade")return false;show("arcade");return true;};
show("arcade");
