interface FallbackGeneratorOptions {
  prompt: string;
  style: string;
  duration: number;
  instrumental: boolean;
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

function midiToFrequency(midi: number): number {
  return 440 * Math.pow(2, (midi - 69) / 12);
}

function writeString(view: DataView, offset: number, value: string): void {
  for (let index = 0; index < value.length; index += 1) {
    view.setUint8(offset + index, value.charCodeAt(index));
  }
}

function toWavBuffer(samples: Int16Array, sampleRate: number): Buffer {
  const bytesPerSample = 2;
  const numChannels = 1;
  const blockAlign = numChannels * bytesPerSample;
  const byteRate = sampleRate * blockAlign;
  const dataSize = samples.length * bytesPerSample;
  const buffer = new ArrayBuffer(44 + dataSize);
  const view = new DataView(buffer);

  writeString(view, 0, "RIFF");
  view.setUint32(4, 36 + dataSize, true);
  writeString(view, 8, "WAVE");
  writeString(view, 12, "fmt ");
  view.setUint32(16, 16, true);
  view.setUint16(20, 1, true);
  view.setUint16(22, numChannels, true);
  view.setUint32(24, sampleRate, true);
  view.setUint32(28, byteRate, true);
  view.setUint16(32, blockAlign, true);
  view.setUint16(34, 16, true);
  writeString(view, 36, "data");
  view.setUint32(40, dataSize, true);

  let byteOffset = 44;
  for (let index = 0; index < samples.length; index += 1) {
    view.setInt16(byteOffset, samples[index], true);
    byteOffset += 2;
  }

  return Buffer.from(buffer);
}

export function generateFallbackAudioDataUri({
  prompt,
  style,
  duration,
  instrumental
}: FallbackGeneratorOptions): string {
  const safeDuration = Math.max(8, Math.min(duration, 30));
  const sampleRate = 22050;
  const totalSamples = sampleRate * safeDuration;
  const seed = hashText(`${prompt}:${style}:${safeDuration}:${instrumental ? "i" : "v"}`);
  const random = createSeededRandom(seed);

  const styleScales: Record<string, number[]> = {
    "Pop": [60, 64, 67, 69, 72],
    "EDM": [57, 60, 64, 69, 72],
    "Hip-Hop": [48, 51, 55, 58, 60],
    "Cinematic": [50, 55, 57, 62, 65],
    "Acoustic": [52, 55, 59, 62, 64]
  };
  const scale = styleScales[style] ?? [60, 62, 65, 67, 69];
  const chordRoots = [0, 2, 4, 1];

  const samples = new Int16Array(totalSamples);
  const bpm = 120 + Math.floor(random() * 20);
  const beatDuration = 60 / bpm;
  const barDuration = beatDuration * 4;

  for (let index = 0; index < totalSamples; index += 1) {
    const time = index / sampleRate;
    const bar = Math.floor(time / barDuration);
    const beatInBar = Math.floor((time % barDuration) / beatDuration);
    const beatProgress = (time % beatDuration) / beatDuration;

    const rootIndex = (bar + chordRoots[bar % chordRoots.length]) % scale.length;
    const bassFrequency = midiToFrequency(scale[rootIndex] - 12);
    const melodyFrequency = midiToFrequency(scale[(rootIndex + beatInBar + 1) % scale.length] + 12);
    const padFrequency = midiToFrequency(scale[(rootIndex + 2) % scale.length]);

    const kickEnvelope = Math.exp(-beatProgress * 12);
    const kick = Math.sin(2 * Math.PI * (55 - beatProgress * 30) * time) * kickEnvelope * 0.22;

    const bassEnvelope = 0.3 + 0.7 * (1 - beatProgress);
    const bass = Math.sin(2 * Math.PI * bassFrequency * time) * bassEnvelope * 0.24;

    const melodyEnvelope = Math.sin(Math.PI * beatProgress) ** 1.8;
    const melody =
      (Math.sin(2 * Math.PI * melodyFrequency * time) +
        0.4 * Math.sin(2 * Math.PI * melodyFrequency * 2 * time)) *
      melodyEnvelope *
      0.18;

    const pad =
      Math.sin(2 * Math.PI * padFrequency * time) *
      (0.14 + 0.05 * Math.sin(2 * Math.PI * 0.35 * time));

    const vocalLayer = instrumental
      ? 0
      : Math.sin(2 * Math.PI * (220 + 30 * Math.sin(2 * Math.PI * 1.5 * time)) * time) *
        (0.04 + 0.06 * Math.max(0, Math.sin(2 * Math.PI * 2 * time)));

    const mixed = kick + bass + melody + pad + vocalLayer;
    const clamped = Math.max(-1, Math.min(1, mixed));
    samples[index] = Math.round(clamped * 32767);
  }

  const wavBuffer = toWavBuffer(samples, sampleRate);
  return `data:audio/wav;base64,${wavBuffer.toString("base64")}`;
}
