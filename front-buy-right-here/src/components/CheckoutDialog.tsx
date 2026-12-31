import { useEffect, useRef, type FormEvent } from 'react'
import type { CartItem } from './ProductCard'

export type DeliveryDetails = {
  recipient: string
  email: string
  phone: string
  streetAddress: string
  city: string
  postalCode: string
  country: string
}

type CheckoutDialogProps = {
  cartItems: CartItem[]
  deliveryDetails: DeliveryDetails
  profileLoading: boolean
  profileError: string | null
  checkoutError: string | null
  submitting: boolean
  onDeliveryDetailsChange: (details: DeliveryDetails) => void
  onSubmit: () => void
  onClose: () => void
}

function CheckoutDialog({
  cartItems,
  deliveryDetails,
  profileLoading,
  profileError,
  checkoutError,
  submitting,
  onDeliveryDetailsChange,
  onSubmit,
  onClose,
}: Readonly<CheckoutDialogProps>) {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const total = cartItems.reduce((sum, item) => sum + item.product.price * item.quantity, 0)

  useEffect(() => {
    const dialog = dialogRef.current
    dialog?.showModal()
    return () => dialog?.close()
  }, [])

  const submit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    onSubmit()
  }

  const updateField = (field: keyof DeliveryDetails, value: string) => {
    onDeliveryDetailsChange({ ...deliveryDetails, [field]: value })
  }

  return (
    <dialog
      ref={dialogRef}
      className="modal"
      aria-labelledby="checkout-title"
      onClose={() => {
        if (!dialogRef.current?.open) onClose()
      }}
      onClick={(event) => {
        if (event.target === event.currentTarget) dialogRef.current?.close()
      }}
    >
      <div className="modal-box max-h-[90vh] w-11/12 max-w-3xl overflow-y-auto border border-primary/20 bg-base-100/90 p-5 shadow-2xl backdrop-blur-xl sm:p-8">
        <button
          className="btn btn-circle btn-ghost btn-sm absolute right-3 top-3"
          type="button"
          aria-label="Close checkout"
          onClick={() => dialogRef.current?.close()}
        >
          <span aria-hidden="true">✕</span>
        </button>
        <h2 id="checkout-title" className="pr-10 text-2xl font-semibold">Review your order</h2>
        <p className="mt-1 text-sm text-base-content/60">Confirm your items and delivery details.</p>

        <section className="mt-6" aria-label="Order summary">
          <ul className="divide-y divide-base-content/10">
            {cartItems.map(({ product, quantity }) => (
              <li key={product.id} className="flex justify-between gap-4 py-3 text-sm">
                <span>{product.name} <span className="text-base-content/60">× {quantity}</span></span>
                <span className="shrink-0 font-semibold">{(product.price * quantity).toFixed(2)} €</span>
              </li>
            ))}
          </ul>
          <div className="flex justify-between border-t border-base-content/10 pt-3 font-bold">
            <span>Total</span>
            <span>{total.toFixed(2)} €</span>
          </div>
        </section>

        <form className="mt-6 space-y-4" onSubmit={submit}>
          <h3 className="font-semibold">Delivery details</h3>
          {profileLoading && <p className="text-sm text-base-content/60">Loading your Keycloak profile…</p>}
          {profileError && <p className="text-sm text-error" role="alert">{profileError} You can still enter the details manually.</p>}
          <fieldset className="grid gap-4 sm:grid-cols-2" disabled={profileLoading}>
            <label className="form-control">
              <span className="label-text mb-2">Recipient</span>
              <input className="input input-bordered w-full" autoComplete="name" required value={deliveryDetails.recipient} onChange={(event) => updateField('recipient', event.target.value)} />
            </label>
            <label className="form-control">
              <span className="label-text mb-2">Email</span>
              <input className="input input-bordered w-full" type="email" autoComplete="email" required value={deliveryDetails.email} onChange={(event) => updateField('email', event.target.value)} />
            </label>
            <label className="form-control">
              <span className="label-text mb-2">Phone</span>
              <input className="input input-bordered w-full" type="tel" autoComplete="tel" required value={deliveryDetails.phone} onChange={(event) => updateField('phone', event.target.value)} />
            </label>
            <label className="form-control sm:col-span-2">
              <span className="label-text mb-2">Street address</span>
              <input className="input input-bordered w-full" autoComplete="street-address" required value={deliveryDetails.streetAddress} onChange={(event) => updateField('streetAddress', event.target.value)} />
            </label>
            <label className="form-control">
              <span className="label-text mb-2">City</span>
              <input className="input input-bordered w-full" autoComplete="address-level2" required value={deliveryDetails.city} onChange={(event) => updateField('city', event.target.value)} />
            </label>
            <label className="form-control">
              <span className="label-text mb-2">Postal code</span>
              <input className="input input-bordered w-full" autoComplete="postal-code" required value={deliveryDetails.postalCode} onChange={(event) => updateField('postalCode', event.target.value)} />
            </label>
            <label className="form-control sm:col-span-2">
              <span className="label-text mb-2">Country</span>
              <input className="input input-bordered w-full" autoComplete="country-name" required value={deliveryDetails.country} onChange={(event) => updateField('country', event.target.value)} />
            </label>
          </fieldset>
          {checkoutError && <p className="text-sm text-error" role="alert">{checkoutError}</p>}
          <div className="modal-action">
            <button className="btn btn-ghost" type="button" onClick={() => dialogRef.current?.close()} disabled={submitting}>Cancel</button>
            <button className="btn btn-primary" type="submit" disabled={profileLoading || submitting || cartItems.length === 0}>
              {submitting ? 'Submitting…' : 'Checkout'}
            </button>
          </div>
        </form>
      </div>
    </dialog>
  )
}

export default CheckoutDialog
