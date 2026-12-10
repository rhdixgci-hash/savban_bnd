import {apiGet,DEMO_ORG} from "@/lib/api";
type Order={id:string;customerId:string;vehicleReference:string|null;status:string;description:string|null;createdAt:string};
export default async function Operations(){
 const rows=await apiGet<Order[]>(`/api/v1/organizations/${DEMO_ORG}/service-orders`);
 return <><header className="top"><div><div className="eyebrow">ERP / عملیات خدمات</div><h1>سفارش‌های خدمات</h1></div><span className="user">Service Operations</span></header>
 <div className="section-head"><h2>سفارش‌ها</h2><span className="muted">{rows?.length??0} مورد</span></div>
 <div className="panel">{rows?.length?<table className="table"><thead><tr><th>شناسه</th><th>مشتری</th><th>وسیله</th><th>وضعیت</th></tr></thead><tbody>{rows.map(o=><tr key={o.id}><td>{o.id.slice(0,8)}</td><td>{o.customerId.slice(0,8)}</td><td>{o.vehicleReference||"—"}</td><td><span className="pill">{o.status}</span></td></tr>)}</tbody></table>:<div className="empty">هنوز سفارشی ثبت نشده است.</div>}</div>
 </>;
}
