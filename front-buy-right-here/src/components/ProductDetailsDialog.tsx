import { useEffect, useRef, useState, type FormEvent } from 'react'
import productPlaceholder from '../assets/productPlaceholder.webp'
import { StockLabel } from '../types/StockLabel'
import type { Product } from './ProductCard'
import { getStockStatus } from './stockStatus'

type ProductDetailsDialogProps = {
  product: Product
  categoryName?: string
  brandName?: string
  onClose: () => void
  onAddToCart: (quantity: number) => void
}

function ProductDetailsDialog({
  product,
  categoryName,
  brandName,
  onClose,
  onAddToCart,
}: Readonly<ProductDetailsDialogProps>) {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const [quantity, setQuantity] = useState('1')
  const [selectedImage, setSelectedImage] = useState(0)
  const [failedImages, setFailedImages] = useState<number[]>([])
  const images = product.imageUrls?.length ? product.imageUrls : [productPlaceholder]
  const soldOut = product.stock === 0 || product.stockLabel === StockLabel.SOLD_OUT
  const stockStatus = getStockStatus(product.stockLabel)
  const attributes = Object.entries(product.attributes ?? {})
  const reviewCount = product.totalReviews ?? 0
  const normalizedRating = Math.max(0, Math.min(5, product.rating ?? 0))

  useEffect(() => {
    const dialog = dialogRef.current
    dialog?.showModal()
    return () => dialog?.close()
  }, [])

  const addToCart = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const parsedQuantity = Number(quantity)
    if (!Number.isInteger(parsedQuantity) || parsedQuantity <= 0 || soldOut) return
    onAddToCart(parsedQuantity)
  }

  const displayedImage = failedImages.includes(selectedImage)
    ? productPlaceholder
    : images[selectedImage]

  return (
    <dialog
      ref={dialogRef}
      className="modal"
      aria-labelledby="product-details-title"
      onClose={() => {
        if (!dialogRef.current?.open) onClose()
      }}
      onClick={(event) => {
        if (event.target === event.currentTarget) dialogRef.current?.close()
      }}
    >
      <div className="modal-box max-h-[90vh] w-11/12 max-w-5xl overflow-y-auto border border-primary/20 bg-base-100/85 p-5 shadow-2xl backdrop-blur-xl sm:p-8">
        <button
          className="btn btn-circle btn-ghost btn-sm absolute right-3 top-3"
          type="button"
          aria-label="Close product details"
          onClick={() => dialogRef.current?.close()}
        >
          <span aria-hidden="true">✕</span>
        </button>
        <div className="grid gap-8 pt-5 md:grid-cols-2">
          <div>
            <figure className="aspect-square overflow-hidden rounded-box border border-base-content/10 bg-base-200/70">
              <img
                className="size-full object-contain"
                src={displayedImage}
                alt={product.name}
                onError={() => setFailedImages((current) => [...current, selectedImage])}
              />
            </figure>
            {images.length > 1 && (
              <div className="mt-3 flex gap-2 overflow-x-auto pb-1" aria-label="Product images">
                {images.map((image, index) => (
                  <button
                    key={`${image}-${index}`}
                    className={`size-16 shrink-0 overflow-hidden rounded-btn border ${
                      selectedImage === index ? 'border-primary' : 'border-base-content/15'
                    }`}
                    type="button"
                    aria-label={`View image ${index + 1}`}
                    aria-pressed={selectedImage === index}
                    onClick={() => setSelectedImage(index)}
                  >
                    <img
                      className="size-full object-cover"
                      src={failedImages.includes(index) ? productPlaceholder : image}
                      alt=""
                    />
                  </button>
                ))}
              </div>
            )}
          </div>
          <section className="flex flex-col">
            <p className="text-xs font-extrabold uppercase tracking-[0.2em] text-primary">Product details</p>
            <h2 id="product-details-title" className="mt-2 pr-8 text-3xl font-semibold text-base-content">
              {product.name}
            </h2>
            {product.rating !== undefined && (
              <div
                className="mt-3 flex items-center gap-2"
                role="img"
                aria-label={`${normalizedRating.toFixed(1)} out of 5 stars, ${reviewCount} ${
                  reviewCount === 1 ? 'review' : 'reviews'
                }`}
              >
                <span className="flex items-center gap-0.5" aria-hidden="true">
                  {Array.from({ length: 5 }, (_, index) => {
                    const fillPercent = Math.max(0, Math.min(1, normalizedRating - index)) * 100
                    return (
                      <span key={index} className="relative inline-flex">
                        <svg className="size-5 fill-current text-base-content/20" viewBox="0 0 20 20">
                          <path d="m10 1.5 2.6 5.3 5.9.9-4.25 4.15 1 5.85L10 14.95l-5.25 2.75 1-5.85L1.5 7.7l5.9-.9L10 1.5Z" />
                        </svg>
                        <svg
                          className="absolute inset-0 size-5 fill-current text-amber-400"
                          viewBox="0 0 20 20"
                          style={{ clipPath: `inset(0 ${100 - fillPercent}% 0 0)` }}
                        >
                          <path d="m10 1.5 2.6 5.3 5.9.9-4.25 4.15 1 5.85L10 14.95l-5.25 2.75 1-5.85L1.5 7.7l5.9-.9L10 1.5Z" />
                        </svg>
                      </span>
                    )
                  })}
                </span>
                <span className="text-sm font-semibold">{normalizedRating.toFixed(1)}</span>
                <span className="text-sm text-base-content/60">
                  ({reviewCount} {reviewCount === 1 ? 'review' : 'reviews'})
                </span>
              </div>
            )}
            <div className="mt-4 flex flex-wrap gap-2">
              {categoryName && <span className="badge badge-outline">{categoryName}</span>}
              {brandName && <span className="badge badge-outline">{brandName}</span>}
            </div>
            <p className="mt-6 whitespace-pre-line leading-relaxed text-base-content/75">
              {product.description || 'No description available.'}
            </p>
            <dl className="mt-6 grid grid-cols-2 gap-3 rounded-box border border-primary/10 bg-primary/5 p-4 text-sm">
              <dt className="text-base-content/60">Availability</dt>
              <dd className="text-right font-medium">
                {stockStatus ? (
                  <span className={`font-bold badge ${stockStatus.className}`}>
                    {stockStatus.text}
                  </span>
                ) : soldOut ? (
                  'Sold out'
                ) : product.stock != null ? (
                  `${product.stock} units`
                ) : (
                  'Availability unknown'
                )}
              </dd>
              {product.brand && (
                <>
                  <dt className="text-base-content/60">Brand</dt>
                  <dd className="text-right font-medium">{product.brand}</dd>
                </>
              )}
            </dl>
            {attributes.length > 0 && (
              <section className="mt-5" aria-labelledby="product-specifications-title">
                <h3 id="product-specifications-title" className="mb-3 text-sm font-bold uppercase tracking-wide">
                  Specifications
                </h3>
                <dl className="grid grid-cols-1 gap-2 sm:grid-cols-2">
                  {attributes.map(([name, value]) => (
                    <div
                      key={name}
                      className="min-w-0 rounded-btn border border-base-content/5 bg-base-100/45 p-3"
                    >
                      <dt className="text-xs capitalize text-base-content/60">
                        {name.replace(/[_-]+/g, ' ')}
                      </dt>
                      <dd className="mt-1 break-words text-sm font-medium">{value}</dd>
                    </div>
                  ))}
                </dl>
              </section>
            )}
            <div className="mt-auto pt-7">
              <p className="text-3xl font-bold text-primary">{product.price.toFixed(2)} €</p>
              <form className="mt-5 flex flex-wrap items-end gap-3" onSubmit={addToCart}>
                <label className="form-control w-24">
                  <span className="label-text mb-2">Quantity</span>
                  <input
                    className="input input-bordered w-full bg-base-100/70"
                    type="number"
                    min="1"
                    max={product.stock ?? undefined}
                    step="1"
                    value={quantity}
                    disabled={soldOut}
                    onChange={(event) => setQuantity(event.target.value)}
                    required
                  />
                </label>
                <button className="btn btn-primary flex-1" type="submit" disabled={soldOut}>
                  {soldOut ? 'Out of stock' : 'Add to cart'}
                </button>
              </form>
            </div>
          </section>
        </div>
      </div>
    </dialog>
  )
}

export default ProductDetailsDialog
