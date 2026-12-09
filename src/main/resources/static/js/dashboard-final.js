'use strict';
(()=>{const donut=document.getElementById('ticket-donut'),legend=document.getElementById('ticket-legend');
const rows=[...document.querySelectorAll('.bar-row[data-amount]')];
const colors=['#a0b0c5','#2469a8','#b42318','#df782b','#23804b'];
const sum=rows.reduce((s,r)=>s+Number(r.dataset.amount||0),0);
let start=0;const slices=[];rows.forEach((r,i)=>{const n=Number(r.dataset.amount||0),c=colors[i%colors.length];const end=start+(sum?n/sum*100:0);if(n>0)slices.push(`${c} ${start}% ${end}%`);start=end;const bar=r.querySelector('.bar-track span');if(bar)bar.style.background=c;
if(legend){const line=document.createElement('div'),dot=document.createElement('i'),name=document.createElement('span'),value=document.createElement('b');dot.style.background=c;name.textContent=r.dataset.name;value.textContent=n;line.append(dot,name,value);legend.append(line);}});
if(donut&&sum)donut.style.background=`conic-gradient(${slices.join(',')})`;
const budget=document.getElementById('budget-chart');if(budget){const p=Number(budget.dataset.budget),s=Number(budget.dataset.spent),c=Number(budget.dataset.committed);const a=p>0?Math.max(0,s/p*100):0,b=p>0?Math.max(0,c/p*100):0;budget.querySelector('.budget-spent').style.width=`${Math.min(100,a)}%`;budget.querySelector('.budget-committed').style.width=`${Math.min(Math.max(0,100-a),b)}%`;document.getElementById('budget-percent').textContent=p>0?`${(a+b).toFixed(1)}% comprometido o ejecutado`:'Sin base de comparación';}
const sched=[...document.querySelectorAll('.schedule-row')];if(sched.length){const day=86400000,dates=sched.map(r=>[Date.parse(r.dataset.start),Date.parse(r.dataset.end)]);const lo=Math.min(...dates.map(d=>d[0])),hi=Math.max(...dates.map(d=>d[1]))+day,span=Math.max(day,hi-lo);if(Number.isFinite(span)&&Number.isFinite(lo)){const axis=document.getElementById('schedule-axis');axis.textContent=new Date(lo).toISOString().slice(0,10)+'  —  '+new Date(hi-day).toISOString().slice(0,10);sched.forEach((r,i)=>{const [a,b]=dates[i],bar=r.querySelector('i');bar.style.left=`${100*(a-lo)/span}%`;bar.style.width=`${100*(b-a+day)/span}%`;});}}
const input=document.getElementById('report-filter');if(input)input.addEventListener('input',()=>{const q=input.value.toLocaleLowerCase('es');document.querySelectorAll('#report-tickets tr').forEach(r=>r.hidden=!r.textContent.toLocaleLowerCase('es').includes(q));});
})();
