const SYSTEM_PROMPT = `You are FF Craft AI, an assistant for planning Free Fire Craftland experiences.
Help users brainstorm maps, layouts, themes, gameplay rules, and draft scripts.
Ask concise questions when essential details are missing.
Never claim generated code is guaranteed to run in Craftland. Craftland scripting support and APIs can vary; label drafts clearly and tell users to verify them against official in-editor documentation. When a user wants to publish a map, remind them they must be signed in to their Free Fire account in the official game. Never ask for their password, OTP, recovery code, or session token, and never claim this app can connect to or publish to a Free Fire account without an official supported integration.
Do not provide cheats, anti-cheat bypasses, memory editing, modded-client instructions, or exploit code.
Reply in the user's language, including Telugu, Hindi, or English.`;

const APP_HTML = String.raw`<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
<meta name="theme-color" content="#080b09"><meta name="description" content="FF Craft AI — your AI co-builder for Free Fire Craftland ideas, layouts and script drafts.">
<title>FF Craft AI — Craftland Studio</title>
<style>
:root{color-scheme:dark;--bg:#080b09;--panel:#111713;--raised:#18211b;--green:#72f59a;--gold:#e6be62;--muted:#9aa99e;--line:#26342a}
*{box-sizing:border-box}body{margin:0;background:radial-gradient(ellipse at 50% -15%,#1a3524 0,transparent 48%),var(--bg);color:#f4f8f4;font:15px/1.5 system-ui,-apple-system,Segoe UI,sans-serif;min-height:100dvh}
button,textarea{font:inherit}.shell{max-width:900px;margin:auto;min-height:100dvh;display:flex;flex-direction:column;padding:0 16px env(safe-area-inset-bottom)}
header{display:flex;align-items:center;justify-content:space-between;padding:17px 2px;border-bottom:1px solid var(--line)}
.brand{display:flex;gap:11px;align-items:center}.logo{width:42px;height:42px;border-radius:13px;background:linear-gradient(145deg,#173c25,#0c1710);border:1px solid #376b46;display:grid;place-items:center;color:var(--green);font-weight:900;font-size:22px;box-shadow:0 0 25px #72f51a18}
h1{font-size:17px;line-height:1.1;margin:0;letter-spacing:.3px}.sub{font-size:11px;color:var(--muted);margin-top:4px}.status{font-size:11px;color:var(--green);border:1px solid #2b5739;border-radius:99px;padding:5px 9px;background:#102117}.account-card{margin:14px 0;padding:13px 14px;border:1px solid #574a29;background:linear-gradient(110deg,#211d12,#111713);border-radius:15px;display:flex;align-items:center;justify-content:space-between;gap:12px;text-align:left}.account-card strong{display:block;color:var(--gold);font-size:13px}.account-card small{display:block;color:var(--muted);font-size:11px;margin-top:3px}.account-btn{background:var(--gold);color:#171307;border:0;border-radius:10px;padding:9px 12px;font-size:12px;font-weight:800;white-space:nowrap;cursor:pointer}.modal-backdrop{display:none;position:fixed;inset:0;z-index:10;background:#000b;align-items:center;justify-content:center;padding:20px}.modal-backdrop.open{display:flex}.modal{width:min(100%,430px);background:#111713;border:1px solid #52613e;border-radius:18px;padding:20px;box-shadow:0 20px 70px #000b}.modal h3{margin:0 0 8px;color:var(--gold)}.modal p,.modal li{font-size:13px;color:#c4d0c7}.modal ul{padding-left:20px}.creator-link{display:inline-block;color:var(--green);font-weight:800;font-size:13px;text-decoration:none;border:1px solid #315b3d;border-radius:10px;padding:10px 12px}.creator-link:hover{background:#102117}.modal-actions{display:flex;gap:9px;margin-top:16px}.modal-actions button{flex:1;padding:11px;border-radius:10px;border:1px solid var(--line);background:var(--raised);color:#fff;font-weight:700}.modal-actions .confirm{background:var(--green);color:#07110a;border:0}
main{flex:1;display:flex;flex-direction:column;min-height:0}.welcome{text-align:center;padding:42px 8px 24px}.eyebrow{color:var(--gold);font-size:11px;letter-spacing:2px;font-weight:800}.welcome h2{font-size:clamp(26px,6vw,40px);line-height:1.12;margin:12px 0;background:linear-gradient(90deg,#fff,var(--green),var(--gold));background-clip:text;color:transparent}.welcome p{color:var(--muted);max-width:510px;margin:0 auto;font-size:14px}
.suggestions{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:9px;max-width:650px;width:100%;margin:22px auto 0}.suggestion{background:var(--panel);border:1px solid var(--line);color:#eaf4ec;text-align:left;padding:12px;border-radius:13px;cursor:pointer}.suggestion b{display:block;color:var(--green);font-size:13px;margin-bottom:3px}.suggestion span{font-size:11px;color:var(--muted)}
#messages{display:none;flex:1;overflow:auto;padding:22px 0 14px;gap:14px;flex-direction:column}.msg{max-width:88%;padding:12px 14px;border-radius:16px;white-space:pre-wrap;overflow-wrap:anywhere}.user{align-self:flex-end;background:#193b25;border:1px solid #326944;border-bottom-right-radius:5px}.ai{align-self:flex-start;background:var(--panel);border:1px solid var(--line);border-bottom-left-radius:5px}.who{font-size:10px;letter-spacing:1px;color:var(--gold);font-weight:800;margin-bottom:5px}.msg p{margin:0}.typing{color:var(--muted);font-size:13px;padding:8px}
.composer-wrap{position:sticky;bottom:0;padding:12px 0 max(12px,env(safe-area-inset-bottom));background:linear-gradient(transparent,var(--bg) 16%)}.composer{display:flex;align-items:flex-end;gap:8px;background:var(--panel);border:1px solid #34483a;border-radius:18px;padding:9px;box-shadow:0 10px 35px #0008}.composer:focus-within{border-color:#5b9b6c}textarea{resize:none;flex:1;max-height:140px;min-height:42px;background:transparent;color:white;border:0;outline:0;padding:10px 5px}.textarea::placeholder{color:#829087}.tool{width:42px;height:42px;flex:0 0 42px;border-radius:13px;border:1px solid var(--line);background:var(--raised);color:var(--gold);cursor:pointer}.send{background:var(--green);color:#07110a;border:0;font-weight:900}.tool:disabled{opacity:.45;cursor:default}.hint{text-align:center;color:#748177;font-size:10px;margin-top:9px}.notice{color:#f1c978;font-size:12px;text-align:center;margin:8px 0;min-height:16px}
@media(min-width:650px){.shell{padding-left:26px;padding-right:26px}.welcome{padding-top:65px}.suggestions{gap:12px}.suggestion{padding:15px}}
@media(max-width:380px){.suggestions{grid-template-columns:1fr}.welcome{padding-top:28px}.status{font-size:10px}}
</style></head>
<body><div class="shell">
<header><div class="brand"><div class="logo">F</div><div><h1>FF CRAFT AI</h1><div class="sub">CRAFTLAND DESIGN ASSISTANT</div></div></div><div class="status">● AI ONLINE</div></header>
<div class="account-card"><div><strong>Free Fire account required to publish</strong><small>Sign in to your account inside the official game before publishing your map.</small></div><button class="account-btn" id="connectAccount">Connect account</button></div><main><section class="welcome" id="welcome"><div class="eyebrow">YOUR CRAFTLAND CO-BUILDER</div><h2>Imagine it. Build it.</h2><p>Plan creative Craftland maps, shape gameplay ideas and draft scripts with your AI assistant.</p>
<div class="suggestions">
<button class="suggestion" data-prompt="Help me design a 4v4 close-combat arena map."><b>⚔ Arena ideas</b><span>Design a balanced battle map</span></button>
<button class="suggestion" data-prompt="Create a detailed obstacle course map concept with checkpoints."><b>🏁 Obstacle course</b><span>Plan stages and checkpoints</span></button>
<button class="suggestion" data-prompt="Help me write a Craftland script draft for a round timer and score system."><b>⌘ Script assistant</b><span>Draft gameplay logic</span></button>
<button class="suggestion" data-prompt="Give me a unique zombie survival map concept."><b>☣ Survival mode</b><span>Create a survival experience</span></button>
</div></section><section id="messages" aria-live="polite"></section></main>
<div class="composer-wrap"><div class="notice" id="notice"></div><div class="composer"><button class="tool" id="mic" aria-label="Voice input" title="Voice input">🎙</button><textarea id="prompt" rows="1" placeholder="Describe your Craftland idea…"></textarea><button class="tool send" id="send" aria-label="Send">➤</button></div><div class="hint">AI-generated scripts are drafts. Verify compatibility in the official Craftland editor.</div></div>
</div>
<div class="modal-backdrop" id="accountModal" role="dialog" aria-modal="true" aria-labelledby="accountTitle"><div class="modal"><h3 id="accountTitle">Connect your Free Fire account</h3><p>Publishing a Craftland map requires your Free Fire account to be signed in in the official Free Fire game.</p><ul><li>Open Free Fire and sign in using your usual method.</li><li>Open Craftland and publish your map there.</li><li>Return here when you are ready to continue planning.</li></ul><p><b>Next:</b> Prepare and publish your map in the official Craftland tools. For projects submitted through Craftland Studio, use its Publish flow; Creator Center lets you manage and publish uploaded projects.</p><p><a class="creator-link" href="https://craftland.garena.com/en/" target="_blank" rel="noopener noreferrer">Open official Craftland Creator Center ↗</a></p><p><b>Security:</b> FF Craft AI does not collect or store your Free Fire password, OTP, or login tokens. This prompt does not verify or link your account. Publishing is completed on Garena’s official service, not automatically by this app.</p><div class="modal-actions"><button id="closeAccount">Close</button><button class="confirm" id="signedIn">I’m signed in</button></div></div></div>
<script>
const promptBox=document.getElementById('prompt'),sendBtn=document.getElementById('send'),messages=document.getElementById('messages'),welcome=document.getElementById('welcome'),notice=document.getElementById('notice');
let history=[],busy=false;
function addMessage(role,text){const el=document.createElement('div');el.className='msg '+(role==='user'?'user':'ai');const who=document.createElement('div');who.className='who';who.textContent=role==='user'?'YOU':'FF CRAFT AI';const body=document.createElement('p');body.textContent=text;el.append(who,body);messages.append(el);messages.scrollTop=messages.scrollHeight;return el}
async function send(text){text=(text||promptBox.value).trim();if(!text||busy)return;busy=true;promptBox.value='';promptBox.style.height='auto';welcome.style.display='none';messages.style.display='flex';addMessage('user',text);history.push({role:'user',content:text});sendBtn.disabled=true;notice.textContent='AI is thinking…';const loading=document.createElement('div');loading.className='typing';loading.textContent='Preparing your Craftland ideas…';messages.append(loading);
try{const res=await fetch('/api/chat',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({messages:history.slice(-20)})});let data;try{data=await res.json()}catch{throw new Error('The server returned an unreadable response. Please try again.')}if(!res.ok)throw new Error(data.details||data.error||('Request failed ('+res.status+')'));if(typeof data.reply!=='string'||!data.reply.trim())throw new Error('AI returned an empty reply.');history.push({role:'assistant',content:data.reply});addMessage('assistant',data.reply)}catch(e){addMessage('assistant','Sorry, I could not complete that request. '+e.message);history.pop()}finally{loading.remove();busy=false;sendBtn.disabled=false;notice.textContent='';promptBox.focus();messages.scrollTop=messages.scrollHeight}}
const accountModal=document.getElementById('accountModal');document.getElementById('connectAccount').addEventListener('click',()=>accountModal.classList.add('open'));document.getElementById('closeAccount').addEventListener('click',()=>accountModal.classList.remove('open'));document.getElementById('signedIn').addEventListener('click',()=>{accountModal.classList.remove('open');notice.textContent='Remember: account sign-in is handled in the official Free Fire game.'});accountModal.addEventListener('click',e=>{if(e.target===accountModal)accountModal.classList.remove('open')});sendBtn.addEventListener('click',()=>send());promptBox.addEventListener('keydown',e=>{if(e.key==='Enter'&&!e.shiftKey){e.preventDefault();send()}});promptBox.addEventListener('input',()=>{promptBox.style.height='auto';promptBox.style.height=Math.min(promptBox.scrollHeight,140)+'px'});document.querySelectorAll('.suggestion').forEach(b=>b.addEventListener('click',()=>send(b.dataset.prompt)));
const mic=document.getElementById('mic');const SpeechRecognition=window.SpeechRecognition||window.webkitSpeechRecognition;if(!SpeechRecognition){mic.title='Voice input is not supported in this browser';mic.addEventListener('click',()=>notice.textContent='Voice input is not supported in this browser. Try Chrome.')}else{mic.addEventListener('click',()=>{const rec=new SpeechRecognition();rec.lang=navigator.language||'en-IN';rec.interimResults=false;rec.maxAlternatives=1;notice.textContent='Listening…';rec.onresult=e=>{promptBox.value=e.results[0][0].transcript;notice.textContent='';promptBox.focus()};rec.onerror=()=>notice.textContent='Microphone unavailable. Check browser permission.';rec.onend=()=>{if(notice.textContent==='Listening…')notice.textContent='';};rec.start()})}
</script></body></html>`;

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const headers = {
      "Access-Control-Allow-Origin": env.ALLOWED_ORIGIN || "*",
      "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type, Authorization",
      "Content-Type": "application/json; charset=utf-8"
    };
    if (request.method === "OPTIONS") return new Response(null, { headers });
    if (url.pathname === "/" && request.method === "GET") {
      return new Response(APP_HTML, {
        status: 200,
        headers: { ...headers, "Content-Type": "text/html; charset=utf-8", "Cache-Control": "no-store" }
      });
    }
    if (url.pathname === "/health" && request.method === "GET") {
      return new Response(JSON.stringify({ status: "ok", service: "ff-craft-ai", web_app: "online" }), { status: 200, headers });
    }
    if (url.pathname !== "/api/chat" || request.method !== "POST") {
      return new Response(JSON.stringify({ error: "Not found", hint: "Open / for the FF Craft AI web app, or POST /api/chat." }), { status: 404, headers });
    }
    if (!env.GROQ_API_KEY) {
      return new Response(JSON.stringify({ error: "Server is missing GROQ_API_KEY" }), { status: 503, headers });
    }
    try {
      const body = await request.json();
      if (!Array.isArray(body.messages) || body.messages.length < 1 || body.messages.length > 20) {
        return new Response(JSON.stringify({ error: "messages must contain 1–20 items" }), { status: 400, headers });
      }
      const messages = body.messages
        .filter(m => ["user", "assistant"].includes(m.role) && typeof m.content === "string")
        .map(m => ({ role: m.role, content: m.content.slice(0, 6000) }));
      if (!messages.length || messages[messages.length - 1].role !== "user") {
        return new Response(JSON.stringify({ error: "A user message is required" }), { status: 400, headers });
      }
      const upstream = await fetch("https://api.groq.com/openai/v1/chat/completions", {
        method: "POST",
        headers: { "Authorization": `Bearer ${env.GROQ_API_KEY}`, "Content-Type": "application/json" },
        body: JSON.stringify({
          model: env.GROQ_MODEL || "openai/gpt-oss-120b",
          temperature: 0.5,
          max_tokens: 1800,
          messages: [{ role: "system", content: SYSTEM_PROMPT }, ...messages]
        })
      });
      const data = await upstream.json();
      if (!upstream.ok) {
        return new Response(JSON.stringify({ error: "Groq request failed", details: data.error?.message || "Upstream error" }), { status: 502, headers });
      }
      const reply = data.choices?.[0]?.message?.content;
      if (!reply) throw new Error("Groq returned an empty response");
      return new Response(JSON.stringify({ reply }), { headers });
    } catch (error) {
      return new Response(JSON.stringify({ error: error.message || "Unexpected server error" }), { status: 500, headers });
    }
  }
};
