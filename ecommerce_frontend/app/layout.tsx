import type { Metadata } from "next";
import { Inter } from "next/font/google";
import "./globals.css";
import Navbar from "@/components/Navbar"; // Nhớ import Navbar ở đây

const inter = Inter({ subsets: ["latin"] });

export const metadata: Metadata = {
  title: "Tech Shop 2026",
  description: "E-commerce platform by Gemini",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className={inter.className}>
        <Navbar />
        {/* Thêm padding-top (pt-20) để nội dung không bị Navbar che mất vì Navbar dùng fixed */}
        <main className="pt-20 min-h-screen bg-gray-50">
          {children}
        </main>
      </body>
    </html>
  );
}