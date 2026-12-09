'use strict';
(()=>{const asset=(name)=>new URL('../css/'+name,document.currentScript.src).href;const paths={
home:'M3 10l9-7 9 7v10h-6v-6H9v6H3z',
users:'M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M22 21v-2a4 4 0 0 0-3-4 M16 3a4 4 0 0 1 0 8',
works:'M3 21V7l9-4 9 4v14 M3 21h18 M8 21v-5h8v5 M8 10h2 M14 10h2',
tickets:'M4 4h16v16H4z M8 9h8 M8 13h8 M8 17h5',
kanban:'M3 4h5v16H3z M10 4h5v11h-5z M17 4h4v8h-4z',
money:'M3 6h18v12H3z M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6 M6 12h.01 M18 12h.01',
cart:'M3 3h2l2 12h12l2-9H6 M9 20h.01 M18 20h.01',
box:'M3 7l9-4 9 4v10l-9 4-9-4z M3 7l9 4 9-4 M12 11v10',
risk:'M12 3l10 17H2z M12 9v4 M12 16h.01',
files:'M5 3h9l5 5v13H5z M14 3v6h5 M8 13h8 M8 17h6',
chart:'M3 3v18h18 M7 16v-5 M12 16V7 M17 16v-9',
model:'M12 3v5 M5 13h14 M5 13v5 M19 13v5 M9 3h6v5H9z M2 18h6v3H2z M16 18h6v3h-6z M12 8v5',
portal:'M4 4h16v16H4z M8 9h8 M8 13h8'
};
const icon=(d)=>{const ns='http://www.w3.org/2000/svg',s=document.createElementNS(ns,'svg'),p=document.createElementNS(ns,'path');s.setAttribute('viewBox','0 0 24 24');s.setAttribute('fill','none');s.setAttribute('stroke','currentColor');s.setAttribute('stroke-width','1.65');s.setAttribute('stroke-linecap','round');s.setAttribute('stroke-linejoin','round');s.setAttribute('aria-hidden','true');s.classList.add('nav-icon');p.setAttribute('d',d);s.append(p);return s;};
const links=[...document.querySelectorAll('.sidebar .nav-item')];const rules=[['dashboard','chart'],['economia','money'],['compras','cart'],['materiales','box'],['riesgos','risk'],['expediente','files'],['modelos-ia','model'],['kanban','kanban'],['tickets','tickets'],['usuarios','users'],['personal','personal'],['portal','portal'],['obras','works']];
const key=p=>rules.find(([a])=>p.split('/').includes(a))?.[1]||'home';const current=location.pathname;
links.forEach(a=>{const p=new URL(a.href,location.href).pathname;let k=key(p);if(p==='/personal')k='users';a.prepend(icon(paths[k]||paths.users));a.classList.remove('selected');a.removeAttribute('aria-current');});
const active=links.find(a=>new URL(a.href,location.href).pathname===current)||links.find(a=>key(new URL(a.href,location.href).pathname)===key(current));if(active){active.classList.add('selected');active.setAttribute('aria-current','page');}
const nav=document.querySelector('.sidebar nav');if(nav&&links.length>4){const label=document.createElement('div');label.className='nav-caption';label.textContent='ESPACIO DE TRABAJO';nav.prepend(label);}
document.querySelectorAll('.brand-mark').forEach(el=>{el.textContent='';const img=document.createElement('img');img.src=asset('fezu-logo.png');img.alt='';el.append(img);});
document.querySelectorAll('.sidebar-brand').forEach(el=>{const mark=el.querySelector('.brand-mark'),copy=el.querySelector('span:last-child');if(!mark||!copy||mark===copy)return;const brand=document.createElement('div');brand.className='fezu-name';const name=document.createElement('span');name.textContent='FEZU CONSTRUCCIONES S. A.';brand.append(mark,name);el.prepend(brand);const strong=copy.querySelector('strong');if(strong&&strong.textContent.trim()==='ObraFlow'){strong.textContent='Obra';const accent=document.createElement('span');accent.className='brand-word-accent';accent.textContent='Flow';strong.append(accent);}const small=copy.querySelector('small');if(small&&/FEZU/i.test(small.textContent))small.textContent='Gestion integral de obras';});
const login=document.querySelector('.login-brand');if(login){const cover=document.createElement('img');cover.className='fezu-cover';cover.src=asset('fezu-portada.webp');cover.alt='Ilustracion corporativa de FEZU Construcciones';login.append(cover);}
const checks='M5 12l4 4L19 6', plus='M12 5v14 M5 12h14', arrow='M5 12h14 M12 5l7 7-7 7', save='M4 3h13l3 3v15H4z M8 3v7h8V3 M8 21v-7h8v7', search='M15 15l5 5 M17 10a7 7 0 1 1-14 0 7 7 0 0 1 14 0', download='M12 3v12 M7 10l5 5 5-5 M4 17v4h16v-4';
const norm=s=>s.normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase().trim();
const decorate=el=>{if(el.querySelector('svg')||el.children.length||el.dataset.fezuDecorated)return;const label=norm(el.textContent);if(!label||label.length<3)return;let d=arrow;if(/^(dar de baja|bloquear|rechazar|retirar|registrar bloqueo)/.test(label)){el.classList.add('danger-action');d=paths.risk;}else if(/^(aprobar|aceptar|reactivar|desbloquear|confirmar cumplimiento|confirmar recepcion)/.test(label)){el.classList.add('success-action');d=checks;}else if(/^(registrar|agregar|crear|preparar)/.test(label)){d=plus;}else if(/^(guardar|actualizar)/.test(label)){d=save;}else if(/^(buscar|filtrar)/.test(label)){d=search;}else if(/^(exportar|descargar)/.test(label)){d=download;}const s=icon(d);s.classList.add('button-icon');el.prepend(s);el.dataset.fezuDecorated='1';};
document.querySelectorAll('button.primary,button.secondary,a.primary,a.secondary').forEach(decorate);
// Add visible treatment to action links, not inline ticket references or navigation.
document.querySelectorAll('.panel a:not([class]),.page-head a:not([class])').forEach(a=>{if(/^(abrir|consultar|ver hitos|descargar|exportar|gestionar)/.test(norm(a.textContent))){a.classList.add('action-link');decorate(a);}});
const sectionPaths={'distribucion de tickets':paths.chart,'control economico':paths.money,'alertas predictivas':paths.risk,'recursos y comunicacion':paths.users,'cronograma previsto':paths.tickets,'seguimiento operativo':paths.kanban};
document.querySelectorAll('.panel h2').forEach(h=>{const d=sectionPaths[norm(h.textContent)];if(d){const s=icon(d);s.classList.add('section-icon');h.prepend(s);}});
document.querySelectorAll('.kpis>div').forEach(k=>{const small=k.querySelector('small');if(!small)return;const label=norm(small.textContent);const d=/riesgo|alerta|bloquead/.test(label)?paths.risk:/avance/.test(label)?paths.chart:/personal/.test(label)?paths.users:/material/.test(label)?paths.box:/compra/.test(label)?paths.cart:/document/.test(label)?paths.files:/completad/.test(label)?checks:paths.tickets;const s=icon(d);s.classList.add('metric-icon');small.append(s);});
})();
