import type { Theme } from '../theme'
import logo from '../assets/logo.webp'
import type { CartItem } from './ProductCard'

type SiteHeaderProps = {
  authenticated: boolean
  username?: string
  onLogin: () => void
  onLogout: () => void
  onEditProfile: () => void
  theme: Theme
  onThemeChange: (theme: Theme) => void
  cartItems?: CartItem[]
  onIncreaseCartItem?: (productId: number) => void
  onDecreaseCartItem?: (productId: number) => void
  onRemoveCartItem?: (productId: number) => void
  onClearCart?: () => void
  onProcessOrder?: () => void
  cartError?: string | null
}

function SiteHeader({
  authenticated,
  username,
  onLogin,
  onLogout,
  onEditProfile,
  theme,
  onThemeChange,
  cartItems = [],
  onIncreaseCartItem,
  onDecreaseCartItem,
  onRemoveCartItem,
  onClearCart,
  onProcessOrder,
  cartError,
}: Readonly<SiteHeaderProps>) {
  const cartQuantity = cartItems.reduce((total, item) => total + item.quantity, 0)
  const cartTotal = cartItems.reduce((total, item) => total + item.product.price * item.quantity, 0)

  return (
    <header className="mx-auto grid w-full max-w-7xl grid-cols-[1fr_auto] items-center border-b border-base-300 py-3 md:grid-cols-[1fr_auto_1fr]">
      <a className="flex items-center" href="/" aria-label="Buy Right Here home">
        <img className="h-14 w-20 object-contain" src={logo} alt="Buy Right Here" />
      </a>
      <nav className="hidden items-center gap-6 justify-self-center text-sm font-bold md:flex" aria-label="Main navigation">
        <a className="text-base-content/70 transition-colors hover:text-primary" href="/">Home</a>
        <a className="text-base-content/70 transition-colors hover:text-primary" href="/products">Products</a>
      </nav>
      <div className="flex items-center justify-self-end gap-1 md:gap-3">
        <details className="dropdown dropdown-end">
          <summary className="btn btn-circle btn-ghost list-none" aria-label="Open shopping cart">
            <svg
              aria-hidden="true"
              xmlns="http://www.w3.org/2000/svg"
              className="h-5 w-5"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth="2"
                d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13 5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm-8 2a2 2 0 1 1-4 0 2 2 0 0 1 4 0z"
              />
            </svg>
            {cartQuantity > 0 && (
              <span className="badge badge-primary badge-sm absolute right-0 top-0">{cartQuantity}</span>
            )}
          </summary>
          <div className="card card-sm dropdown-content z-10 mt-3 w-80 bg-base-100 shadow">
            <div className="card-body">
              <span className="text-lg font-bold">Shopping cart</span>
              {cartItems.length === 0 ? (
                <>
                  <span className="text-base-content/70">Your cart is empty.</span>
                  {!authenticated && <span className="text-sm text-base-content/60">Log in to save items between sessions.</span>}
                  {cartError && <span className="text-sm text-error" role="alert">{cartError}</span>}
                  <div className="card-actions">
                    <a className="btn btn-primary btn-block" href="/products">Browse products</a>
                  </div>
                </>
              ) : (
                <>
                  {cartError && <span className="text-sm text-error" role="alert">{cartError}</span>}
                  <ul className="max-h-64 space-y-3 overflow-y-auto">
                    {cartItems.map(({ product, quantity, available }) => (
                      <li key={product.id} className="border-b border-base-content/10 pb-3 text-sm last:border-0">
                        <div className="flex items-start justify-between gap-3">
                          <span className="min-w-0">
                            <span className="block truncate font-medium">{product.name}</span>
                            <span className="text-base-content/60">{product.price.toFixed(2)} € each</span>
                            {available === false && <span className="block text-warning">Stock may be insufficient</span>}
                          </span>
                          <span className="shrink-0 font-semibold">
                            {(quantity * product.price).toFixed(2)} €
                          </span>
                        </div>
                        <div className="mt-2 flex items-center gap-2">
                          <button
                            className="btn btn-square btn-xs"
                            type="button"
                            aria-label={`Decrease ${product.name} quantity`}
                            disabled={!authenticated}
                            onClick={() => onDecreaseCartItem?.(product.id)}
                          >
                            −
                          </button>
                          <span className="min-w-5 text-center" aria-label={`Quantity: ${quantity}`}>{quantity}</span>
                          <button
                            className="btn btn-square btn-xs"
                            type="button"
                            aria-label={`Increase ${product.name} quantity`}
                            disabled={!authenticated}
                            onClick={() => onIncreaseCartItem?.(product.id)}
                          >
                            +
                          </button>
                          <button
                            className="btn btn-ghost btn-xs ml-auto text-error"
                            type="button"
                            disabled={!authenticated}
                            onClick={() => onRemoveCartItem?.(product.id)}
                          >
                            Remove
                          </button>
                        </div>
                      </li>
                    ))}
                  </ul>
                  <div className="flex items-center justify-between border-t border-base-content/10 pt-3">
                    <span className="font-bold">Subtotal</span>
                    <span className="font-bold">{cartTotal.toFixed(2)} €</span>
                  </div>
                  <div className="card-actions">
                    <button className="btn btn-ghost btn-sm" type="button" disabled={!authenticated} onClick={onClearCart}>
                      Clear cart
                    </button>
                    <button className="btn btn-primary btn-sm flex-1" type="button" onClick={onProcessOrder}>
                      Process order
                    </button>
                  </div>
                </>
              )}
            </div>
          </div>
        </details>
        <details className="dropdown dropdown-end md:hidden">
          <summary className="btn btn-square btn-ghost list-none" aria-label="Open navigation menu">
            <svg
              aria-hidden="true"
              xmlns="http://www.w3.org/2000/svg"
              fill="none"
              viewBox="0 0 24 24"
              className="inline-block h-5 w-5 stroke-current"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth="2"
                d="M4 6h16M4 12h16M4 18h16"
              />
            </svg>
          </summary>
          <nav
            className="dropdown-content z-10 mt-3"
            aria-label="Mobile navigation"
          >
            <ul className="menu w-52 rounded-box bg-base-100 p-2 shadow">
              <li><a className="text-base-content/70 transition-colors hover:text-primary" href="/">Home</a></li>
              <li><a className="text-base-content/70 transition-colors hover:text-primary" href="/products">Products</a></li>
            </ul>
          </nav>
        </details>
        <label className="swap swap-rotate" title={theme === 'light' ? 'Switch to dark mode' : 'Switch to light mode'}>
          <input
            type="checkbox"
            checked={theme === 'light'}
            onChange={() => onThemeChange(theme === 'light' ? 'dark' : 'light')}
            aria-label={theme === 'light' ? 'Switch to dark mode' : 'Switch to light mode'}
          />
          <svg
            className="swap-on h-8 w-8 fill-current"
            xmlns="http://www.w3.org/2000/svg"
            viewBox="0 0 24 24"
            aria-hidden="true"
          >
            <path d="M5.64,17l-.71.71a1,1,0,0,0,0,1.41,1,1,0,0,0,1.41,0l.71-.71A1,1,0,0,0,5.64,17ZM5,12a1,1,0,0,0-1-1H3a1,1,0,0,0,0,2H4A1,1,0,0,0,5,12Zm7-7a1,1,0,0,0,1-1V3a1,1,0,0,0-2,0V4A1,1,0,0,0,12,5ZM5.64,7.05a1,1,0,0,0,.7.29,1,1,0,0,0,.71-.29,1,1,0,0,0,0-1.41l-.71-.71A1,1,0,0,0,4.93,6.34Zm12,.29a1,1,0,0,0,.7-.29l.71-.71a1,1,0,1,0-1.41-1.41L17,5.64a1,1,0,0,0,0,1.41A1,1,0,0,0,17.66,7.34ZM21,11H20a1,1,0,0,0,0,2h1a1,1,0,0,0,0-2Zm-9,8a1,1,0,0,0-1,1v1a1,1,0,0,0,2,0V20A1,1,0,0,0,12,19ZM18.36,17A1,1,0,0,0,17,18.36l.71.71a1,1,0,0,0,1.41,0,1,1,0,0,0,0-1.41ZM12,6.5A5.5,5.5,0,1,0,17.5,12,5.51,5.51,0,0,0,12,6.5Zm0,9A3.5,3.5,0,1,1,15.5,12,3.5,3.5,0,0,1,12,15.5Z" />
          </svg>
          <svg
            className="swap-off h-8 w-8 fill-current"
            xmlns="http://www.w3.org/2000/svg"
            viewBox="0 0 24 24"
            aria-hidden="true"
          >
            <path d="M21.64,13a1,1,0,0,0-1.05-.14,8.05,8.05,0,0,1-3.37.73A8.15,8.15,0,0,1,9.08,5.49a8.59,8.59,0,0,1,.25-2A1,1,0,0,0,8,2.36,10.14,10.14,0,1,0,22,14.05,1,1,0,0,0,21.64,13Zm-9.5,6.69A8.14,8.14,0,0,1,7.08,5.22v.27A10.15,10.15,0,0,0,17.22,15.63a9.79,9.79,0,0,0,2.1-.22A8.11,8.11,0,0,1,12.14,19.73Z" />
          </svg>
        </label>
        {authenticated ? (
          <>
            <button
              className="btn btn-ghost btn-sm h-auto min-h-0 gap-2 p-0 text-sm font-bold text-base-content"
              type="button"
              aria-label={`Edit profile for ${username ?? 'user'}`}
              onClick={onEditProfile}
            >
              <div className="avatar">
                <div className="mask mask-squircle w-9">
                  <img
                    alt={`Avatar of ${username ?? 'user'}`}
                    src="https://img.daisyui.com/images/profile/demo/distracted1@192.webp"
                  />
                </div>
              </div>
              <span className="hidden md:inline">{username}</span>
            </button>
            <button className="btn btn-outline btn-sm" onClick={onLogout}>Log out</button>
          </>
        ) : (
          <button className="btn btn-primary btn-sm" onClick={onLogin}>Log in</button>
        )}
      </div>
    </header>
  )
}

export default SiteHeader
