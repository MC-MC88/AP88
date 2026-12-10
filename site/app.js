const $=id=>document.getElementById(id)
const themes={"Dark Blue":["#0b132b","#1c2541","#5bc0be","#0b132b","#ffffff","#8d99ae"],"Cyber Punk":["#1a1a1a","#2d2d2d","#ff5722","#ffffff","#ffffff","#b0b0b0"],"Rose Pink":["#fff0f5","#ffdde6","#e91e63","#ffffff","#333333","#888888"],"Pastel Purple":["#e0f7fa","#b2ebf2","#9c27b0","#ffffff","#333333","#6f6f6f"],"Clean Light":["#ffffff","#f1f3f5","#2196f3","#ffffff","#000000","#757575"],"AMOLED Black":["#000000","#121212","#ffffff","#000000","#ffffff","#aaaaaa"]}
const root=document.documentElement.style
let pin=""
function theme(name){["bg","surface","primary","on","text","sub"].forEach((k,i)=>root.setProperty("--"+k,themes[name][i]));[...$("themes").children].forEach(b=>b.setAttribute("aria-pressed",b.textContent===name))}
function draw(){$("dots").innerHTML=pin.split("").map(()=>"<i></i>").join("")}
function press(k){
if(k==="⌫")pin=pin.slice(0,-1)
else if(pin.length<8)pin+=k
draw()
if(pin.length===4){
if(pin==="1234"){$("hint").textContent="Unlocked. The app stays open while you use it.";pin=""}
else{$("phone").classList.remove("shake");void $("phone").offsetWidth;$("phone").classList.add("shake");$("hint").textContent="Wrong PIN. Try 1 2 3 4.";pin=""}
draw()}}
Object.keys(themes).forEach(n=>{const b=document.createElement("button");b.textContent=n;b.onclick=()=>theme(n);$("themes").append(b)})
"123456789".split("").concat(["","0","⌫"]).forEach(k=>{const b=document.createElement("button");b.textContent=k;if(k)b.onclick=()=>press(k);else b.style.visibility="hidden";$("pad").append(b)})
theme("Dark Blue")
