import { useState } from 'react'
import productPlaceholder from '../assets/productPlaceholder.webp'
import { StockLabel } from '../types/StockLabel'

export type Product = {
  id: number
  categoryId: number
  brandId: number | null
  name: string
  description: string
  price: number
  stock: number | null
  stockLabel?: StockLabel | null
  imageUrls?: string[]
  brand?: string
  rating?: number
}

type ProductCardProps = {
  product: Product
  categoryName?: string
  brandName?: string
}

export function ProductCardSkeleton() {
  return (
    <article className="card w-full bg-base-100 shadow-sm" aria-hidden="true">
      <figure className="aspect-[1.2] bg-base-200">
        <div className="skeleton size-full rounded-none" />
      </figure>
      <div className="card-body">
        <div className="skeleton h-6 w-3/4" />
        <div className="skeleton h-4 w-full" />
        <div className="skeleton h-4 w-5/6" />
        <div className="card-actions mt-2 items-center justify-between">
          <div className="skeleton h-6 w-20" />
          <div className="skeleton h-6 w-20 rounded-full" />
        </div>
      </div>
    </article>
  )
}

function getStockStatus(stockLabel?: StockLabel | null) {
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

function ProductCard({ product, categoryName, brandName }: Readonly<ProductCardProps>) {
  const stockStatus = getStockStatus(product.stockLabel)
  const imageUrl = product.imageUrls?.[0]
  const [failedImageUrl, setFailedImageUrl] = useState<string | null>(null)
  const imageSource = imageUrl && failedImageUrl !== imageUrl ? imageUrl : productPlaceholder

  return (
    <article className="card w-full bg-base-100/20 backdrop-blur-md border border-white/20 shadow-sm transition hover:-translate-y-1 hover:shadow-lg">
      <figure className="aspect-[1.2] bg-base-200">
        <img
          className="size-full object-cover"
          src={imageSource}
          alt={product.name}
          onError={() => setFailedImageUrl(imageUrl ?? '')}
        />
      </figure>
      <div className="card-body">
        <h2 className="card-title">
          {product.name}
        </h2>
        <div className="flex flex-wrap gap-2">
          {categoryName && <span className="badge badge-outline">{categoryName}</span>}
          {brandName && <span className="badge badge-outline">{brandName}</span>}
        </div>
        <p className="min-h-11 text-sm text-base-content/60">{product.description}</p>
        <div className="card-actions mt-2 items-center justify-between">
          <strong className="text-lg text-base-content">{product.price.toFixed(2)} €</strong>
          {stockStatus && (
            <span className={`font-bold badge ${stockStatus.className}`}>
              {stockStatus.text}
            </span>
          )}
        </div>
      </div>
    </article>
  )
}

export default ProductCard
