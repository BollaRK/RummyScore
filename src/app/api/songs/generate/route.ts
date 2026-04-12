import { NextResponse } from "next/server";
import { generateFallbackAudioDataUri } from "@/lib/music/fallback-generator";
import { tryGenerateWithHuggingFace } from "@/lib/music/huggingface";
import { generateLyrics, generateSongTitle } from "@/lib/music/lyrics";
import type { GeneratedSong, GeneratorMode } from "@/types/song";

export const runtime = "nodejs";

const ALLOWED_STYLES = ["Pop", "EDM", "Hip-Hop", "Cinematic", "Acoustic", "Lo-Fi"];

interface GenerateSongBody {
  prompt?: string;
  style?: string;
  duration?: number;
  instrumental?: boolean;
  customLyrics?: string;
}

function sanitizeText(value: unknown): string {
  if (typeof value !== "string") {
    return "";
  }
  return value.trim().replace(/\s+/g, " ");
}

function clampDuration(value: unknown): number {
  if (typeof value !== "number" || Number.isNaN(value)) {
    return 16;
  }
  return Math.max(8, Math.min(Math.floor(value), 30));
}

export async function POST(request: Request): Promise<Response> {
  let payload: GenerateSongBody;
  try {
    payload = (await request.json()) as GenerateSongBody;
  } catch {
    return NextResponse.json({ error: "Invalid JSON payload." }, { status: 400 });
  }

  const prompt = sanitizeText(payload.prompt);
  if (!prompt || prompt.length < 6) {
    return NextResponse.json(
      { error: "Prompt should be at least 6 characters long." },
      { status: 400 }
    );
  }

  const style = ALLOWED_STYLES.includes(payload.style ?? "") ? (payload.style as string) : "Pop";
  const duration = clampDuration(payload.duration);
  const instrumental = Boolean(payload.instrumental);
  const customLyrics = sanitizeText(payload.customLyrics);
  const lyrics = instrumental
    ? "Instrumental"
    : customLyrics || generateLyrics({ prompt, style });

  let mode: GeneratorMode = "fallback";
  let audioUrl = "";
  let warning: string | null = null;

  try {
    const huggingFaceTrack = await tryGenerateWithHuggingFace({
      prompt,
      style,
      lyrics,
      instrumental,
      duration
    });

    if (huggingFaceTrack) {
      mode = "huggingface";
      audioUrl = huggingFaceTrack.dataUri;
    } else {
      audioUrl = generateFallbackAudioDataUri({ prompt, style, duration, instrumental });
    }
  } catch (error) {
    warning =
      error instanceof Error
        ? `AI model unavailable: ${error.message}. Switched to local fallback generation.`
        : "AI model unavailable. Switched to local fallback generation.";
    audioUrl = generateFallbackAudioDataUri({ prompt, style, duration, instrumental });
  }

  const song: GeneratedSong = {
    id: crypto.randomUUID(),
    title: generateSongTitle(prompt, style),
    prompt,
    style,
    duration,
    instrumental,
    lyrics,
    audioUrl,
    mode,
    createdAt: new Date().toISOString()
  };

  return NextResponse.json({
    song,
    warning
  });
}
