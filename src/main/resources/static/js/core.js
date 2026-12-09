'use strict';
// Drag opens the appropriate form; the server alone validates and persists transitions.
let dragged=null;
const destinations={
  PENDIENTE:{EN_PROCESO:'iniciar',BLOQUEADO:'bloquear'},
  EN_PROCESO:{BLOQUEADO:'bloquear',PENDIENTE_REVISION:'revision'},
  BLOQUEADO:{PENDIENTE:'resolver',EN_PROCESO:'resolver'},
  PENDIENTE_REVISION:{COMPLETADO:'aceptar',EN_PROCESO:'corregir'}
};
document.querySelectorAll('.ticket-card').forEach(card=>{
  card.addEventListener('dragstart',e=>{dragged=card;e.dataTransfer.effectAllowed='move';e.dataTransfer.setData('text/plain',card.dataset.url);});
  card.addEventListener('dragend',()=>{dragged=null;document.querySelectorAll('.drop-target').forEach(el=>el.classList.remove('drop-target'));});
});
document.querySelectorAll('.kanban-col').forEach(col=>{
  col.addEventListener('dragover',e=>{if(dragged&&destinations[dragged.dataset.estado]?.[col.dataset.estado]){e.preventDefault();e.dataTransfer.dropEffect='move';col.classList.add('drop-target');}});
  col.addEventListener('dragleave',e=>{if(!col.contains(e.relatedTarget))col.classList.remove('drop-target');});
  col.addEventListener('drop',e=>{e.preventDefault();col.classList.remove('drop-target');if(!dragged)return;const anchor=destinations[dragged.dataset.estado]?.[col.dataset.estado];if(anchor==='iniciar'){const form=document.getElementById('kanban-start');if(form){form.action=form.action.replace(/\/0\/iniciar$/, '/'+dragged.dataset.id+'/iniciar');form.submit();return;}}if(anchor)window.location.assign(dragged.dataset.url+'#'+anchor);});
});
