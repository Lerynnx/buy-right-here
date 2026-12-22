import { StockLabel } from '../types/StockLabel'

export function getStockStatus(stockLabel?: StockLabel | null) {
  switch (stockLabel) {
    case StockLabel.SOLD_OUT:
      return { text: 'Sold out', className: 'badge-neutral' }
    case StockLabel.LAST_UNITS:
      return { text: 'Last units', className: 'badge-error' }
    case StockLabel.LOW_STOCK:
      return { text: 'Low stock', className: 'badge-warning' }
    case StockLabel.IN_STOCK:
      return { text: 'Stock', className: 'badge-success' }
    default:
      return null
  }
}
