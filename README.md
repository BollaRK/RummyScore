# SonicForge AI Studio

A Suno-inspired web application for generating music and song drafts from text prompts.

## What it includes

- Prompt-first song generation workflow
- Style selector (Pop, EDM, Hip-Hop, Cinematic, Acoustic, Lo-Fi)
- Optional instrumental mode or custom lyrics
- Queue-like generation cards with loading/error/ready states
- Built-in audio player + WAV download
- Local history persistence in browser storage
- Server-side generation pipeline:
  - **Primary:** Hugging Face Inference API (when `HF_API_KEY` is configured)
  - **Fallback:** deterministic local synthesizer that produces playable WAV output

## Tech stack

- Next.js (App Router) + React + TypeScript
- API routes for backend generation orchestration
- Plain CSS for styling

## Getting started

1. Install dependencies:

   ```bash
   npm install
   ```

2. (Optional but recommended) Configure model-backed generation in `.env.local`:

   ```bash
   HF_API_KEY=your_huggingface_api_key
   HF_MODEL=facebook/musicgen-small
   ```

3. Start the development server:

   ```bash
   npm run dev
   ```

4. Open [http://localhost:3000](http://localhost:3000).

## Scripts

- `npm run dev` – start local dev server
- `npm run build` – production build
- `npm run start` – run production server
- `npm run lint` – lint codebase
- `npm run typecheck` – run TypeScript checks

## API

### `POST /api/songs/generate`

Request body:

```json
{
  "prompt": "An uplifting synth-pop anthem about chasing impossible dreams",
  "style": "Pop",
  "duration": 16,
  "instrumental": false,
  "customLyrics": ""
}
```

Response:

```json
{
  "song": {
    "id": "uuid",
    "title": "Neon Frequency",
    "prompt": "...",
    "style": "Pop",
    "duration": 16,
    "instrumental": false,
    "lyrics": "...",
    "audioUrl": "data:audio/wav;base64,...",
    "mode": "huggingface",
    "createdAt": "2026-04-12T00:00:00.000Z"
  },
  "warning": null
}
```
