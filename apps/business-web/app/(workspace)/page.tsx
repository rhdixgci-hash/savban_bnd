import {apiGet,DEMO_ORG} from "@/lib/api";
type Summary={customers:number;catalogItems:number;serviceOrders:number};
export default async function Dashboard(){
 const summary=await apiGet<Summary>(`/api/v1/organizations/${DEMO_ORG}/dashboard`);
 return <>
  <header className="top"><div><div className="eyebrow">فضای کاری کسب‌وکار / نمای کلی</div><h1>صبح بخیر، کسب‌وکار شما</h1></div><div className="user">حساب آزمایشی · مدیر</div></header>
  <div className="grid">
   <div className="stat"><span>مشتریان فعال</span><strong>{summary?.customers ?? "—"}</strong><div className="muted">پروفایل‌های ثبت‌شده</div></div>
   <div className="stat"><span>کالا و خدمات</span><strong>{summary?.catalogItems ?? "—"}</strong><div className="muted">اقلام فعال کاتالوگ</div></div>
   <div className="stat"><span>سفارش‌های خدمات</span><strong>{summary?.serviceOrders ?? "—"}</strong><div className="muted">کل سفارش‌های ثبت‌شده</div></div>
  </div>
  <div className="section-head"><h2>ماژول‌های فضای کاری</h2><span className="muted">هسته اولیه ERP و CRM</span></div>
  <div className="page-links"><a href="/customers">مدیریت مشتریان</a><a href="/catalog">کاتالوگ کالا و خدمات</a><a href="/loyalty">باشگاه مشتریان</a><a href="/operations">سفارش‌های خدمات</a></div>
  <div className="section-head"><h2>گام بعدی</h2></div>
  <div className="panel"><div className="empty">ابتدا مشتریان واقعی کسب‌وکار را وارد کنید، سپس سفارش‌ها و تراکنش‌های امتیاز را ثبت کنید. این محیط فعلاً برای توسعه و پایلوت است، نه حسابداری یا صدور فاکتور قانونی.</div></div>
 </>;
}
