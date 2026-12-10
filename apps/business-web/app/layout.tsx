import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "سواربان | پنل کسب‌وکار",
  description: "مدیریت مشتریان، باشگاه مشتریان و عملیات کسب‌وکار",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="fa" dir="rtl"><body>{children}</body></html>;
}
