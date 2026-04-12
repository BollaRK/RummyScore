"use client";

import { FormEvent, useEffect, useMemo, useState } from "react";
import type { GeneratedSong } from "@/types/song";

const STYLE_OPTIONS = ["Pop", "EDM", "Hip-Hop", "Cinematic", "Acoustic", "Lo-Fi"];
const PROMPT_PRESETS = [
  "An uplifting synth-pop anthem about chasing impossible dreams",
  "Dark cinematic trailer track with heavy percussion and choir swells",
  "Lo-fi rain night beat with vinyl texture and mellow electric piano",
  "Feel-good acoustic summer song about road trips and sunsets"
];
const STORAGE_KEY = "sonicforge-generated-songs-v1";

type TrackState =
  | {
      id: string;
      status: "generating";
      prompt: string;
      style: string;
      duration: number;
      instrumental: boolean;
    }
  | {
      id: string;
      status: "ready";
      song: GeneratedSong;
    }
  | {
      id: string;
      status: "error";
      prompt: string;
      message: string;
    };

interface GenerateSongApiResponse {
  song: GeneratedSong;
  warning?: string | null;
}

export default function HomePage(): React.JSX.Element {
  const [prompt, setPrompt] = useState(PROMPT_PRESETS[0]);
  const [style, setStyle] = useState("Pop");
  const [duration, setDuration] = useState(16);
  const [instrumental, setInstrumental] = useState(false);
  const [customLyrics, setCustomLyrics] = useState("");
  const [tracks, setTracks] = useState<TrackState[]>([]);
  const [isGenerating, setIsGenerating] = useState(false);
  const [notice, setNotice] = useState<string | null>(null);

  useEffect(() => {
    const savedValue = window.localStorage.getItem(STORAGE_KEY);
    if (!savedValue) {
      return;
    }

    try {
      const parsed = JSON.parse(savedValue) as GeneratedSong[];
      setTracks(parsed.map((song) => ({ id: song.id, status: "ready", song })));
    } catch {
      window.localStorage.removeItem(STORAGE_KEY);
    }
  }, []);

  useEffect(() => {
    const readySongs = tracks
      .filter((track): track is Extract<TrackState, { status: "ready" }> => track.status === "ready")
      .map((track) => track.song)
      .slice(0, 12);
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(readySongs));
  }, [tracks]);

  const generationCount = useMemo(
    () =>
      tracks.filter((track): track is Extract<TrackState, { status: "ready" }> => track.status === "ready")
        .length,
    [tracks]
  );

  const handleGenerate = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    if (prompt.trim().length < 6) {
      setNotice("Write a richer prompt (at least 6 characters) for better results.");
      return;
    }

    setIsGenerating(true);
    setNotice(null);

    const requestId = crypto.randomUUID();
    const optimisticTrack: TrackState = {
      id: requestId,
      status: "generating",
      prompt,
      style,
      duration,
      instrumental
    };
    setTracks((previous) => [optimisticTrack, ...previous]);

    try {
      const response = await fetch("/api/songs/generate", {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          prompt,
          style,
          duration,
          instrumental,
          customLyrics
        })
      });

      const payload = (await response.json()) as GenerateSongApiResponse | { error: string };
      if (!response.ok) {
        throw new Error("error" in payload ? payload.error : "Generation failed.");
      }

      const data = payload as GenerateSongApiResponse;
      setTracks((previous) =>
        previous.map((track) =>
          track.id === requestId ? { id: requestId, status: "ready", song: data.song } : track
        )
      );

      if (data.warning) {
        setNotice(data.warning);
      } else {
        setNotice("Track generated successfully.");
      }
    } catch (error) {
      const message = error instanceof Error ? error.message : "Unknown generation error.";
      setTracks((previous) =>
        previous.map((track) =>
          track.id === requestId ? { id: requestId, status: "error", prompt, message } : track
        )
      );
      setNotice(`Generation failed: ${message}`);
    } finally {
      setIsGenerating(false);
    }
  };

  return (
    <main className="page">
      <section className="hero">
        <p className="badge">Suno-style AI music studio</p>
        <h1>SonicForge</h1>
        <p className="hero-subtitle">
          Turn text prompts into complete song ideas. Add your concept, choose a style, and generate
          vocals or instrumentals in seconds.
        </p>
      </section>

      <section className="composer">
        <form onSubmit={handleGenerate} className="composer-form">
          <label>
            Prompt
            <textarea
              value={prompt}
              onChange={(event) => setPrompt(event.target.value)}
              placeholder="Describe mood, instruments, story, and vocal style..."
              rows={4}
              required
            />
          </label>

          <div className="form-grid">
            <label>
              Style
              <select value={style} onChange={(event) => setStyle(event.target.value)}>
                {STYLE_OPTIONS.map((option) => (
                  <option key={option} value={option}>
                    {option}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Duration: {duration}s
              <input
                type="range"
                min={8}
                max={30}
                value={duration}
                onChange={(event) => setDuration(Number(event.target.value))}
              />
            </label>
          </div>

          <label className="checkbox-label">
            <input
              type="checkbox"
              checked={instrumental}
              onChange={(event) => setInstrumental(event.target.checked)}
            />
            Instrumental only
          </label>

          {!instrumental && (
            <label>
              Optional custom lyrics
              <textarea
                value={customLyrics}
                onChange={(event) => setCustomLyrics(event.target.value)}
                placeholder="Leave empty to auto-generate lyrics."
                rows={4}
              />
            </label>
          )}

          <div className="preset-row">
            {PROMPT_PRESETS.map((preset) => (
              <button key={preset} type="button" onClick={() => setPrompt(preset)} className="preset-pill">
                {preset}
              </button>
            ))}
          </div>

          <button className="generate-button" type="submit" disabled={isGenerating}>
            {isGenerating ? "Generating..." : "Generate Song"}
          </button>
        </form>

        <aside className="status-panel">
          <h2>Session</h2>
          <p>{generationCount} completed tracks</p>
          <p>Provider: Hugging Face API when configured, local synth fallback otherwise.</p>
          <p>
            Add <code>HF_API_KEY</code> in <code>.env.local</code> for model-backed generation.
          </p>
          {notice && <p className="notice">{notice}</p>}
        </aside>
      </section>

      <section className="tracks">
        <h2>Generated tracks</h2>
        {tracks.length === 0 ? (
          <div className="empty-card">
            Your generated songs will appear here. Start by entering a creative prompt above.
          </div>
        ) : (
          <div className="track-list">
            {tracks.map((track) => {
              if (track.status === "generating") {
                return (
                  <article className="track-card loading" key={track.id}>
                    <h3>Generating new track...</h3>
                    <p>{track.prompt}</p>
                    <p>
                      {track.style} • {track.duration}s • {track.instrumental ? "Instrumental" : "Song"}
                    </p>
                  </article>
                );
              }

              if (track.status === "error") {
                return (
                  <article className="track-card error" key={track.id}>
                    <h3>Generation failed</h3>
                    <p>{track.prompt}</p>
                    <p>{track.message}</p>
                  </article>
                );
              }

              return (
                <article className="track-card" key={track.id}>
                  <div className="track-header">
                    <h3>{track.song.title}</h3>
                    <span className="mode-chip">{track.song.mode}</span>
                  </div>
                  <p className="track-meta">
                    {track.song.style} • {track.song.duration}s •{" "}
                    {track.song.instrumental ? "Instrumental" : "With vocals"}
                  </p>
                  <p className="track-prompt">{track.song.prompt}</p>
                  {!track.song.instrumental && (
                    <details>
                      <summary>Lyrics</summary>
                      <pre>{track.song.lyrics}</pre>
                    </details>
                  )}
                  <audio controls src={track.song.audioUrl} preload="none" />
                  <a className="download-link" href={track.song.audioUrl} download={`${track.song.title}.wav`}>
                    Download WAV
                  </a>
                </article>
              );
            })}
          </div>
        )}
      </section>
    </main>
  );
}
