import {apiGet,DEMO_ORG} from "@/lib/api";
type Product={id:string;name:string;sku:string|null;unitPrice:string;currency:string;serviceItem:boolean};
export default async function Catalog(){
 const rows=await apiGet<Product[]>(`/api/v1/organizations/${DEMO_ORG}/catalog`);
 return <><header className="top"><div><div className="eyebrow">ERP / مدیریت کاتالوگ</div><h1>کالا و خدمات</h1></div><span className="user">کاتالوگ کسب‌وکار</span></header>
 <div className="section-head"><h2>اقلام فعال</h2><span className="muted">{rows?.length??0} قلم</span></div>
 <div className="panel">{rows?.length?<table className="table"><thead><tr><th>عنوان</th><th>شناسه</th><th>نوع</th><th>قیمت پایه</th></tr></thead><tbody>{rows.map(p=><tr key={p.id}><td>{p.name}</td><td>{p.sku||"—"}</td><td>{p.serviceItem?"خدمت":"کالا"}</td><td>{Number(p.unitPrice).toLocaleString("fa-IR")} {p.currency}</td></tr>)}</tbody></table>:<div className="empty">کاتالوگ خالی است یا API در دسترس نیست.</div>}</div>
 </>;
}
