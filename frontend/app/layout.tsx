import type { Metadata } from "next";
import { Geist, Geist_Mono, DM_Sans, DM_Serif_Display, Questrial } from "next/font/google";
import "./globals.css";
import SessionWrapper from "./Components/SessionWrapper/SessionWrapper";

const geistSans = Geist({
  variable: "--font-geist-sans",
  subsets: ["latin"],
});

const geistMono = Geist_Mono({
  variable: "--font-geist-mono",
  subsets: ["latin"],
});

const dmSans = DM_Sans({
  variable: "--font-dm-sans",
  subsets: ["latin"],
});

const dmSerifDisplay = DM_Serif_Display({
  variable: "--font-dm-serif",
  weight: "400",
});

const questrial = Questrial({
  variable: "--font-questrial",
  weight: "400"
})



export const metadata: Metadata = {
  title: "Roundtable",
  description: "Prototype Web Application",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="en"
      className={`${geistSans.variable} ${geistMono.variable} ${dmSans.variable} ${dmSerifDisplay.variable} ${questrial.variable} h-full antialiased`}
    >
      <body className="min-h-full flex flex-col font-questrial text-text-light">
        <SessionWrapper>
          {children}
        </SessionWrapper>
        </body>
    </html>
  );
}
