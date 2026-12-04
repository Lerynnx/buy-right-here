export const StockLabel = {
  IN_STOCK: 'IN_STOCK',
  LOW_STOCK: 'LOW_STOCK',
  LAST_UNITS: 'LAST_UNITS',
  SOLD_OUT: 'SOLD_OUT',
} as const

export type StockLabel = (typeof StockLabel)[keyof typeof StockLabel]
