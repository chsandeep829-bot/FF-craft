const SYSTEM_PROMPT = `You are FF Craft AI, an assistant for planning Free Fire Craftland experiences.
Help users brainstorm maps, layouts, themes, gameplay rules, and draft scripts.
Ask concise questions when essential details are missing.
Never claim generated code is guaranteed to run in Craftland. Craftland scripting support and APIs can vary; label drafts clearly and tell users to verify them against official in-editor documentation.
Do not provide cheats, anti-cheat bypasses, memory editing, modded-client instructions, or exploit code.
Reply in the user's language, including Telugu, Hindi, or English.`;

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const headers = {
      "Access-Control-Allow-Origin": env.ALLOWED_ORIGIN || "*",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type, Authorization",
      "Content-Type": "application/json"
    };
    if (request.method === "OPTIONS") return new Response(null, { headers });
    // Friendly root response so opening the domain in a browser confirms the service is live.
    if (url.pathname === "/" && request.method === "GET") {
      return new Response(JSON.stringify({
        service: "FF Craft AI API",
        status: "online",
        chat_endpoint: "/api/chat",
        method: "POST"
      }), { status: 200, headers });
    }
    if (url.pathname === "/health" && request.method === "GET") {
      return new Response(JSON.stringify({ status: "ok", service: "ff-craft-ai" }), { status: 200, headers });
    }
    if (url.pathname !== "/api/chat" || request.method !== "POST") {
      return new Response(JSON.stringify({ error: "Not found", hint: "Use GET / for service status or POST /api/chat for AI chat." }), { status: 404, headers });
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
          model: env.GROQ_MODEL || "llama-3.3-70b-versatile",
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
