import express from "express";

const app = express();
app.use(express.json({ limit: "32kb" }));

app.post("/answer", async (req, res) => {
  try {
    const question = String(req.body?.question || "").trim();
    if (!question) return res.status(400).json({ error: "Question is required." });
    if (!process.env.OPENAI_API_KEY) return res.status(500).json({ error: "Server API key is not configured." });

    const response = await fetch("https://api.openai.com/v1/responses", {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${process.env.OPENAI_API_KEY}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model: process.env.OPENAI_MODEL || "gpt-4.1-mini",
        instructions: "You are a patient study assistant. Explain the reasoning clearly. For practice questions, identify the best answer and explain why. If the prompt appears to be a live graded assessment, prioritize teaching the concept and reasoning rather than silently completing or submitting the assessment.",
        input: question
      })
    });

    const data = await response.json();
    if (!response.ok) return res.status(response.status).json({ error: data.error?.message || "OpenAI request failed." });
    const answer = (data.output || [])
      .flatMap(item => item.content || [])
      .filter(item => item.type === "output_text")
      .map(item => item.text)
      .join("\n");
    res.json({ answer: answer || "No text response was returned." });
  } catch (error) {
    res.status(500).json({ error: "Unexpected server error." });
  }
});

app.get("/health", (_req, res) => res.json({ ok: true }));
const port = process.env.PORT || 3000;
app.listen(port, () => console.log(`QuizPilot backend listening on ${port}`));
