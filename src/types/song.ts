export type GeneratorMode = "huggingface" | "fallback";

export interface GeneratedSong {
  id: string;
  title: string;
  prompt: string;
  style: string;
  duration: number;
  instrumental: boolean;
  lyrics: string;
  audioUrl: string;
  mode: GeneratorMode;
  createdAt: string;
}
