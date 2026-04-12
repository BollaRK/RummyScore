import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "SonicForge AI Studio",
  description: "Generate songs and music from text prompts with an AI-first workflow."
};

export default function RootLayout({
  children
}: Readonly<{
  children: React.ReactNode;
}>): React.JSX.Element {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
