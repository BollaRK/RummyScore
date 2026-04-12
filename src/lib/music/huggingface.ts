interface HuggingFaceOptions {
  prompt: string;
  style: string;
  lyrics: string;
  instrumental: boolean;
  duration: number;
}

interface HuggingFaceResult {
  dataUri: string;
  model: string;
}

const DEFAULT_MODEL = "facebook/musicgen-small";

export async function tryGenerateWithHuggingFace({
  prompt,
  style,
  lyrics,
  instrumental,
  duration
}: HuggingFaceOptions): Promise<HuggingFaceResult | null> {
  const apiKey = process.env.HF_API_KEY;
  if (!apiKey) {
    return null;
  }

  const model = process.env.HF_MODEL || DEFAULT_MODEL;
  const mergedPrompt = [
    `Style: ${style}.`,
    `Mood prompt: ${prompt}.`,
    instrumental ? "Instrumental only." : `Lyrics concept: ${lyrics}`
  ].join(" ");

  const response = await fetch(`https://api-inference.huggingface.co/models/${model}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${apiKey}`
    },
    body: JSON.stringify({
      inputs: mergedPrompt,
      parameters: {
        duration
      }
    })
  });

  const contentType = response.headers.get("content-type") ?? "";
  if (!response.ok || contentType.includes("application/json")) {
    let details = `Hugging Face request failed with status ${response.status}.`;
    try {
      const errorBody = (await response.json()) as { error?: string; estimated_time?: number };
      if (errorBody.error) {
        details = errorBody.error;
      } else if (errorBody.estimated_time) {
        details = `Model loading in progress (estimated ${Math.ceil(errorBody.estimated_time)}s).`;
      }
    } catch {
      // Keep generic fallback message.
    }
    throw new Error(details);
  }

  if (!contentType.startsWith("audio/") && contentType !== "application/octet-stream") {
    throw new Error(`Unsupported content type returned by model: ${contentType}`);
  }

  const audioBuffer = Buffer.from(await response.arrayBuffer());
  return {
    dataUri: `data:audio/wav;base64,${audioBuffer.toString("base64")}`,
    model
  };
}
