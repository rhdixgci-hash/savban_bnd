const API = process.env.BUSINESS_API_URL ?? "http://localhost:8086";
export const DEMO_ORG = process.env.NEXT_PUBLIC_DEMO_ORGANIZATION_ID ?? "11111111-1111-4111-8111-111111111111";

export async function apiGet<T>(path: string): Promise<T | null> {
  try {
    const response = await fetch(`${API}${path}`, { cache: "no-store" });
    if (!response.ok) return null;
    return await response.json() as T;
  } catch {
    return null;
  }
}
