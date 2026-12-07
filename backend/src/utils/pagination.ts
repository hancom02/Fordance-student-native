export interface PaginationParams {
  page: number;
  limit: number;
  from: number;
  to: number;
}

export interface PaginationMeta {
  page: number;
  limit: number;
  total: number;
  hasMore: boolean;
}

export function parsePaginationParams(
  query: Record<string, unknown>,
  defaultLimit = 10,
  maxLimit = 50
): PaginationParams {
  const rawPage = Number(query.page);
  const rawLimit = Number(query.limit);

  const page = Number.isFinite(rawPage) && rawPage >= 1 ? Math.floor(rawPage) : 1;
  const limit =
    Number.isFinite(rawLimit) && rawLimit >= 1
      ? Math.min(Math.floor(rawLimit), maxLimit)
      : defaultLimit;

  const from = (page - 1) * limit;
  const to = from + limit - 1;

  return { page, limit, from, to };
}

export function parseLimitParam(
  value: unknown,
  defaultLimit = 10,
  maxLimit = 20
): number {
  const raw = Number(value);
  if (!Number.isFinite(raw) || raw < 1) {
    return defaultLimit;
  }
  return Math.min(Math.floor(raw), maxLimit);
}

export function parseCsvParam(value: unknown): string[] {
  if (typeof value !== 'string') return [];
  return value
    .split(',')
    .map((item) => item.trim())
    .filter((item) => item.length > 0);
}

export function buildPaginationMeta(
  page: number,
  limit: number,
  total: number
): PaginationMeta {
  const safeTotal = Math.max(0, total);
  return {
    page,
    limit,
    total: safeTotal,
    hasMore: page * limit < safeTotal,
  };
}
