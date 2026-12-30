// Draw the lake once. Theme switches reuse this bitmap.
const canvas=document.querySelector("canvas"), ctx=canvas.getContext("2d")
function lake(){
  const w=canvas.width=Math.round(canvas.clientWidth*Math.min(devicePixelRatio,1.5))
  const h=canvas.height=Math.round(canvas.clientHeight*Math.min(devicePixelRatio,1.5))
  const x=w*(w>h?.435:.87),y=h*(w>h?.23:.105),r=Math.min(w,h)*.079
  let seed=42
  const rand=()=> (seed=seed*16807%2147483647)/2147483647
  const sky=ctx.createLinearGradient(0,0,0,h)
  ;["#08102a","#152e65","#437dc8","#85e6fa","#1775bc","#0d305f","#080f22"].forEach((c,i)=>sky.addColorStop(i/6,c))
  ctx.fillStyle=sky;ctx.fillRect(0,0,w,h)
  for(let i=0;i<500;i++){
    ctx.fillStyle="rgba(255,255,255,"+rand()+")"
    const size=rand()*w*.0018
    ctx.fillRect(rand()*w,rand()*h*.44,size,size)
  }
  const glow=ctx.createRadialGradient(x,y,r,x,y,r*5)
  glow.addColorStop(0,"#d2ffffaa");glow.addColorStop(1,"#93faff00")
  ctx.fillStyle=glow;ctx.fillRect(0,0,w,h*.5)
  ctx.fillStyle="#d6fdff";ctx.beginPath();ctx.arc(x,y,r,0,7);ctx.fill()
  for(let j=0;j<3;j++){
    ctx.fillStyle=["#4983ba","#275187","#102958"][j]
    ctx.beginPath();ctx.moveTo(0,h*.5)
    for(let i=0;i<=w;i+=3){
      const amp=Math.min(1,Math.abs(i-x)/w*2.5)
      const rough=.18+.08*Math.sin(i/w*19+j*4)+.035*Math.cos(i/w*61)+.015*Math.sin(i/w*117)+rand()*.01
      ctx.lineTo(i,h*(.45+.023*j-amp*(rough-.047*j)))
    }
    ctx.lineTo(w,h*.5);ctx.fill()
  }
  for(let i=0;i<3400;i++){
    const v=rand()**2, px=rand()*w
    ctx.fillStyle="rgba(180,252,255,"+rand()*(Math.abs(px-x)<r*(1+v)?.84:.34)*(1-v)+")"
    ctx.fillRect(px,h*(.5+v*.5),w*rand()*(.016+v*.1),h*(.001+v*.006))
  }
}
new ResizeObserver(lake).observe(canvas)

const keys=document.querySelector("#keys"), output=document.querySelector("output")
const cat=document.querySelector("#cat"), motion=matchMedia("(prefers-reduced-motion: reduce)")
let value="",upper=false,symbols=false
function draw(){
  keys.replaceChildren()
  const rows=symbols?["1234567890","@#$%&-+()","!?.,:;/"]:["qwertyuiop","asdfghjkl","zxcvbnm"]
  const layout=rows.map(s=>Array.from(upper?s.toUpperCase():s))
  layout[2]=[symbols?"ABC":"⇧",...layout[2],"⌫"]
  layout.push([symbols?"ABC":"123",",","space",".","↵"])
  for(const row of layout){
    const el=document.createElement("div")
    el.className="row"
    for(const k of row){
      const b=document.createElement("button")
      b.textContent=k
      if(["⇧","⌫","123","ABC","↵"].includes(k)) b.className="wide"
      if(k==="space") b.className="space"
      b.ariaLabel=({"⇧":"Shift","⌫":"Backspace","↵":"Return"})[k]||k
      b.onclick=()=>press(k,b)
      el.append(b)
    }
    keys.append(el)
  }
}
function press(k,b){
  if(!motion.matches){
    cat.animate([{transform:"rotate(-12deg) translateY(-25%)"},{transform:"none"}],300)
    b?.animate([{transform:"scale(.87)",background:"var(--ice)"},{transform:"scale(1)"}],240)
  }
  if(k==="⇧"){upper=!upper;draw();keys.children[2].firstChild.focus();return}
  if(["ABC","123"].includes(k)){symbols=k==="123";upper=false;draw();keys.lastChild.firstChild.focus();return}
  value=k==="⌫"?value.slice(0,-1):k==="clear"?"":(value+({"space":" ","↵":" ↵ "}[k]||k)).slice(-80)
  output.textContent=value||"Try typing here"
  output.scrollLeft=output.scrollWidth
}
draw()
cat.onclick=()=>press("♡")
document.querySelector("#clear").onclick=()=>press("clear")
document.addEventListener("keydown",e=>{
  if(e.target.closest("details,.wrap,footer,#install")||document.querySelector(".sky").getBoundingClientRect().bottom<=0)return
  if(e.ctrlKey||e.altKey||e.metaKey||e.isComposing)return
  if(e.target.closest("a,button")&&["Enter"," "].includes(e.key))return
  const k=({"Backspace":"⌫","Enter":"↵"," ":"space"})[e.key]||e.key
  const b=[...keys.querySelectorAll("button")].find(el=>el.textContent===k.toLowerCase())
  if(!b&&!/^[a-z0-9]$/i.test(k))return
  e.preventDefault()
  press(k,b)
})
const themes=[...document.querySelectorAll("[data-theme]")]
const shots=[...document.querySelectorAll("[data-shot]")]
const capture=document.querySelector("#capture")
function showShot(name){
  const active=shots.find(b=>b.dataset.shot===name)
  for(const b of shots)b.setAttribute("aria-pressed",b===active)
  capture.href=capture.firstElementChild.src="shots/"+name+".png"
  capture.firstElementChild.alt=active.textContent+" keyboard on Android"
}
for(const b of shots)b.onclick=()=>showShot(b.dataset.shot)

function theme(name){
  showShot(name)
  document.body.className=name
  for(const b of themes)b.setAttribute("aria-pressed",b.dataset.theme===name)
}
for(const b of themes)b.onclick=()=>{
  theme(b.dataset.theme)
  history.replaceState(null,"","?theme="+b.dataset.theme)
  if(!motion.matches)cat.animate([{transform:"translateY(-40%) rotate(20deg)"},{transform:"none"}],420)
}
const initial=new URLSearchParams(location.search).get("theme")
if(themes.some(b=>b.dataset.theme===initial))theme(initial)
const share=document.querySelector("#share")
share.onclick=async()=>{
  const url=location.href.split("#")[0]
  try{
    if(navigator.share)return await navigator.share({title:"Try my Glassboard theme",url})
    await navigator.clipboard.writeText(url)
    share.lastChild.textContent="Copied!"
    setTimeout(()=>share.lastChild.textContent="Share theme",1800)
  }catch(e){if(e.name!=="AbortError")prompt("Copy theme link",url)}
}
