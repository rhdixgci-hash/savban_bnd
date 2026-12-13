import {apiGet,DEMO_ORG} from "@/lib/api";
type Customer={id:string;fullName:string;mobile:string|null;email:string|null;createdAt:string};
export default async function Customers(){
 const rows=await apiGet<Customer[]>(`/api/v1/organizations/${DEMO_ORG}/customers`);
 return <><header className="top"><div><div className="eyebrow">CRM / ارتباط با مشتری</div><h1>مشتریان</h1></div><span className="user">دفتر مشتریان</span></header>
 <div className="section-head"><h2>فهرست مشتریان</h2><span className="muted">{rows?.length ?? 0} رکورد</span></div>
 <div className="panel">{rows?.length ? <table className="table"><thead><tr><th>نام مشتری</th><th>شماره تماس</th><th>ایمیل</th><th>وضعیت</th></tr></thead><tbody>{rows.map(c=><tr key={c.id}><td>{c.fullName}</td><td>{c.mobile||"—"}</td><td>{c.email||"—"}</td><td><span className="pill">فعال</span></td></tr>)}</tbody></table>:<div className="empty">هنوز مشتری‌ای ثبت نشده یا API در دسترس نیست. ابتدا سرویس Java را اجرا و داده آزمایشی را seed کنید.</div>}</div>
 </>;
}
