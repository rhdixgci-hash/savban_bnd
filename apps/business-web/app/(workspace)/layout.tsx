import Link from "next/link";
export default function WorkspaceLayout({children}:{children:React.ReactNode}){
 return <div className="shell">
  <aside className="sidebar">
   <Link href="/" className="brand">سواربان<small>BUSINESS PLATFORM</small></Link>
   <nav className="nav">
    <Link href="/">نمای کلی</Link><Link href="/customers">مشتریان</Link>
    <Link href="/catalog">کالا و خدمات</Link><Link href="/loyalty">باشگاه مشتریان</Link>
    <Link href="/operations">عملیات و سفارش‌ها</Link>
   </nav>
   <div className="sidebar-note">نسخه آغازین محصول کسب‌وکار<br/>فضای آزمایشی، داده نمونه</div>
  </aside>
  <main className="main">{children}</main>
 </div>
}
