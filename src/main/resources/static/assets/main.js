let siteContent={};
async function api(url,options={}){const r=await fetch(url,options);if(!r.ok)throw new Error(await r.text());return r.json()}
function setText(sel,val){document.querySelectorAll(sel).forEach(e=>e.textContent=val||"")}
function setHref(sel,val){document.querySelectorAll(sel).forEach(e=>e.href=val||"#")}
async function applyContent(){siteContent=await api('/api/content');const c=siteContent;
 setText('[data-site-name]',c.siteName);setText('[data-logo-text]',c.logoText);setText('[data-phone]',c.phone);setText('[data-email]',c.email);setText('[data-address]',c.address);
 setText('[data-hero-title]',c.heroTitle);setText('[data-hero-text]',c.heroText);setText('[data-hero-button1]',c.heroButton1);setText('[data-hero-button2]',c.heroButton2);
 setText('[data-about-title]',c.aboutTitle);setText('[data-about-text]',c.aboutText);setText('[data-home-section-title]',c.homeSectionTitle);setText('[data-home-section-text]',c.homeSectionText);
 setText('[data-services-title]',c.servicesTitle);setText('[data-services-intro]',c.servicesIntro);setText('[data-products-title]',c.productsTitle);setText('[data-products-intro]',c.productsIntro);
 setText('[data-contact-title]',c.contactTitle);setText('[data-contact-intro]',c.contactIntro);setText('[data-footer-text]',c.footerText);setText('[data-updated-date]',c.updatedDate);
 setHref('[data-facebook]',c.facebook);setHref('[data-instagram]',c.instagram);setHref('[data-tiktok]',c.tiktok);setHref('[data-whatsapp]',c.whatsapp);
 document.querySelectorAll('.hero').forEach(e=>e.style.backgroundImage=`url("${c.heroImage}")`);document.querySelectorAll('[data-about-image]').forEach(e=>e.src=c.aboutImage);
 document.querySelectorAll('[data-logo-image]').forEach(img=>{if(c.logoImage){img.src=c.logoImage;img.classList.remove('hidden');img.nextElementSibling?.classList.add('hidden')}})
}
async function getBlocks(type){return api('/api/blocks/'+type)}
function renderCards(containerId,items){const el=document.getElementById(containerId);if(!el)return;el.innerHTML=items.map(i=>`<article class="card"><img src="${i.image}" alt="${i.title}"><div class="card-body"><h3>${i.title}</h3><p>${i.text||''}</p>${i.link?`<a class="btn" href="${i.link}">${i.button||'Découvrir'}</a>`:''}</div></article>`).join('')}
document.addEventListener('DOMContentLoaded',async()=>{await applyContent();const m=document.querySelector('.menu'),n=document.querySelector('nav');m?.addEventListener('click',()=>n.classList.toggle('open'))});
