interface LyricsOptions {
  prompt: string;
  style: string;
}

function hashText(input: string): number {
  let hash = 2166136261;
  for (let index = 0; index < input.length; index += 1) {
    hash ^= input.charCodeAt(index);
    hash = Math.imul(hash, 16777619);
  }
  return hash >>> 0;
}

function createSeededRandom(seed: number): () => number {
  let state = seed || 1;
  return () => {
    state = (state * 1664525 + 1013904223) % 4294967296;
    return state / 4294967296;
  };
}

function pick<T>(items: T[], rng: () => number): T {
  return items[Math.floor(rng() * items.length)];
}

export function generateLyrics({ prompt, style }: LyricsOptions): string {
  const normalizedPrompt = prompt.trim().replace(/\s+/g, " ");
  const rng = createSeededRandom(hashText(`${normalizedPrompt}:${style}`));

  const openers = [
    "Midnight city lights are drawing maps on broken glass",
    "I hear the thunder breathing in the circuit of my chest",
    "We paint tomorrow in the glow of neon rain",
    "Every heartbeat writes a story down the avenue",
    "Silver satellites are humming through the dark"
  ];

  const verses = [
    `Chasing ${normalizedPrompt.toLowerCase()} through the static in the sky`,
    "Falling, then rising like a chorus made of fire",
    "Turn the fear into a rhythm we can ride",
    "I can feel the future moving in your eyes",
    "Take this silence and ignite it with your name"
  ];

  const hooks = [
    "Sing it louder, let the night know who we are",
    "Hold on tight, we are rockets in the dark",
    "No turning back, we are writing in the stars",
    "One more spark and we can set the world on fire"
  ];

  const bridges = [
    `In this ${style.toLowerCase()} dream we never hit the ground`,
    "All these shadows turn to colors when you stay",
    "We bend the skyline with the songs we generate",
    "Pulse by pulse, we turn the chaos into gold"
  ];

  return [
    pick(openers, rng),
    pick(verses, rng),
    pick(verses, rng),
    "",
    pick(hooks, rng),
    pick(hooks, rng),
    "",
    pick(bridges, rng),
    pick(hooks, rng)
  ].join("\n");
}

export function generateSongTitle(prompt: string, style: string): string {
  const nouns = ["Echo", "Pulse", "Skyline", "Dream", "Neon", "Gravity", "Signal", "Voltage"];
  const suffix = ["Anthem", "Story", "Ritual", "Frequency", "Waves", "Afterglow"];

  const rng = createSeededRandom(hashText(`${prompt}:${style}:title`));
  return `${pick(nouns, rng)} ${pick(suffix, rng)}`;
}
