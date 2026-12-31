import { useCallback, useEffect, useState, type FormEvent } from 'react'
import Keycloak from 'keycloak-js'
import backgroundDark from '../assets/backgroundDark.webp'
import backgroundLight from '../assets/backgroundLight.webp'
import Pagination from '../components/Pagination'
import ProductCard, { ProductCardSkeleton, type CartItem, type Product } from '../components/ProductCard'
import ProductDetailsDialog from '../components/ProductDetailsDialog'
import CheckoutDialog, { type DeliveryDetails } from '../components/CheckoutDialog'
import SiteHeader from '../components/SiteHeader'
import StorefrontLayout from '../layouts/StorefrontLayout'
import { getInitialTheme, saveTheme, type Theme } from '../theme'
import type { StockLabel } from '../types/StockLabel'

type CatalogFilters = {
  categoryId: string
  brandId: string
  minPrice: string
  maxPrice: string
  keywordsString: string
}

const emptyFilters: CatalogFilters = {
  categoryId: '',
  brandId: '',
  minPrice: '',
  maxPrice: '',
  keywordsString: '',
}

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8081',
  realm: import.meta.env.VITE_KEYCLOAK_REALM ?? 'buy-right-here',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? 'frontend',
})
const apiUrl = import.meta.env.VITE_API_URL ?? '/api'
const pageSize = 12
const emptyDeliveryDetails: DeliveryDetails = {
  recipient: '',
  email: '',
  phone: '',
  streetAddress: '',
  city: '',
  postalCode: '',
  country: '',
}

function profileValue(value: unknown): string {
  if (typeof value === 'string') return value
  if (Array.isArray(value) && typeof value[0] === 'string') return value[0]
  return ''
}

type CatalogOption = {
  id: number
  name: string
  active: boolean
}

type CartApiResponse = {
  items: Array<{
    productId: number
    quantity: number
    product: {
      id: number
      name: string
      price: number
      stock?: number | null
      stockLabel?: StockLabel | null
    }
    available: boolean
  }>
}

function ProductsPage() {
  const [theme, setTheme] = useState<Theme>(getInitialTheme)
  const [products, setProducts] = useState<Product[]>([])
  const [categories, setCategories] = useState<CatalogOption[]>([])
  const [brands, setBrands] = useState<CatalogOption[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [authenticated, setAuthenticated] = useState(false)
  const [page, setPage] = useState(1)
  const [totalCount, setTotalCount] = useState(0)
  const [filters, setFilters] = useState<CatalogFilters>(emptyFilters)
  const [draftFilters, setDraftFilters] = useState<CatalogFilters>(emptyFilters)
  const [selectedProduct, setSelectedProduct] = useState<Product | null>(null)
  const [cartItems, setCartItems] = useState<CartItem[]>([])
  const [cartError, setCartError] = useState<string | null>(null)
  const [checkoutOpen, setCheckoutOpen] = useState(false)
  const [deliveryDetails, setDeliveryDetails] = useState<DeliveryDetails>(emptyDeliveryDetails)
  const [profileLoading, setProfileLoading] = useState(false)
  const [profileError, setProfileError] = useState<string | null>(null)
  const [checkoutError, setCheckoutError] = useState<string | null>(null)

  const requestCart = useCallback(async (
    method: string,
    path: string,
    body?: { productId?: number; quantity?: number },
  ): Promise<boolean> => {
    try {
      await keycloak.updateToken(30)
      if (!keycloak.token) throw new Error('Log in to use your saved cart.')
      const response = await fetch(`${apiUrl}${path}`, {
        method,
        headers: {
          Authorization: `Bearer ${keycloak.token}`,
          ...(body ? { 'Content-Type': 'application/json' } : {}),
        },
        ...(body ? { body: JSON.stringify(body) } : {}),
      })
      if (!response.ok) {
        const message = (await response.text()).trim()
        throw new Error(message || `Cart request failed (${response.status})`)
      }
      if (response.status === 204) {
        setCartItems([])
      } else {
        const cart = await response.json() as CartApiResponse
        setCartItems(cart.items.map(({ productId, quantity, product, available }) => ({
          product: {
            id: productId,
            categoryId: 0,
            brandId: null,
            name: product.name,
            description: '',
            price: product.price,
            stock: product.stock,
            stockLabel: product.stockLabel,
          },
          quantity,
          available,
        })))
      }
      setCartError(null)
      return true
    } catch (requestError) {
      setCartError(requestError instanceof Error ? requestError.message : 'Cart request failed.')
      return false
    }
  }, [])

  useEffect(() => {
    document.documentElement.dataset.theme = theme
    saveTheme(theme)
  }, [theme])

  const loadProducts = useCallback(async (requestedPage: number, requestedFilters: CatalogFilters) => {
    setLoading(true)
    setError(null)
    try {
      const searchParams = new URLSearchParams({
        offset: String((requestedPage - 1) * pageSize),
        limit: String(pageSize),
      })
      Object.entries(requestedFilters).forEach(([key, value]) => {
        const trimmedValue = value.trim()
        if (trimmedValue) searchParams.set(key, trimmedValue)
      })
      const response = await fetch(`${apiUrl}/products/catalog?${searchParams.toString()}`, {
        headers: keycloak.token ? { Authorization: `Bearer ${keycloak.token}` } : undefined,
      })
      if (response.status === 204) {
        setProducts([])
        setTotalCount(0)
        return
      }
      if (!response.ok) throw new Error(`Products could not be loaded (${response.status})`)
      setTotalCount(Number(response.headers.get('X-Total-Count') ?? 0))
      setProducts((await response.json()) as Product[])
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : 'Unknown error')
    } finally {
      setLoading(false)
    }
  }, [])

  const loadCatalogOptions = useCallback(async () => {
    const [categoriesResponse, brandsResponse] = await Promise.all([
      fetch(`${apiUrl}/products/categories`, {
        headers: keycloak.token ? { Authorization: `Bearer ${keycloak.token}` } : undefined,
      }),
      fetch(`${apiUrl}/products/brands`, {
        headers: keycloak.token ? { Authorization: `Bearer ${keycloak.token}` } : undefined,
      }),
    ])
    if (!categoriesResponse.ok || !brandsResponse.ok) {
      throw new Error('Categories and brands could not be loaded')
    }
    const [loadedCategories, loadedBrands] = await Promise.all([
      categoriesResponse.json() as Promise<CatalogOption[]>,
      brandsResponse.json() as Promise<CatalogOption[]>,
    ])
    setCategories(loadedCategories)
    setBrands(loadedBrands)
  }, [])

  useEffect(() => {
    void keycloak.init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false })
      .then(async (isAuthenticated) => {
        setAuthenticated(isAuthenticated)
        if (isAuthenticated) {
          await requestCart('GET', '/cart')
        } else {
          setCartItems([])
        }
        try {
          await loadCatalogOptions()
        } catch (requestError) {
          setError(requestError instanceof Error ? requestError.message : 'Unknown error')
          setLoading(false)
          return
        }
        void loadProducts(1, emptyFilters)
      })
      .catch(() => {
        setError('The Keycloak session could not be initialized')
        setLoading(false)
      })
  }, [loadCatalogOptions, loadProducts, requestCart])

  const changePage = (requestedPage: number) => {
    if (requestedPage === page) return
    setPage(requestedPage)
    void loadProducts(requestedPage, filters)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const applyFilters = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setFilters(draftFilters)
    setPage(1)
    void loadProducts(1, draftFilters)
  }

  const clearFilters = () => {
    setDraftFilters(emptyFilters)
    setFilters(emptyFilters)
    setPage(1)
    void loadProducts(1, emptyFilters)
  }

  const login = () => void keycloak.login({ redirectUri: window.location.href })
  const logout = () => void keycloak.logout({ redirectUri: window.location.origin })
  const processOrder = async () => {
    if (!authenticated) {
      void keycloak.login({ redirectUri: window.location.href })
      return
    }
    setCheckoutOpen(true)
    setProfileLoading(true)
    setProfileError(null)
    setCheckoutError(null)
    try {
      const profile = await keycloak.loadUserProfile()
      const attributes = profile.attributes ?? {}
      setDeliveryDetails({
        recipient: [profile.firstName, profile.lastName].filter(Boolean).join(' '),
        email: profile.email ?? '',
        phone: profileValue(attributes.phone),
        streetAddress: profileValue(attributes.streetAddress),
        city: profileValue(attributes.city),
        postalCode: profileValue(attributes.postalCode),
        country: profileValue(attributes.country),
      })
    } catch (requestError) {
      setProfileError(requestError instanceof Error ? requestError.message : 'Your Keycloak profile could not be loaded.')
    } finally {
      setProfileLoading(false)
    }
  }

  const submitOrder = () => {
    setCheckoutError('The order service is not connected yet. Your cart has been saved.')
  }
  const username = keycloak.tokenParsed?.preferred_username ?? keycloak.tokenParsed?.name ?? keycloak.tokenParsed?.email
  const totalPages = Math.max(1, Math.ceil(totalCount / pageSize))
  const background = theme === 'dark' ? backgroundDark : backgroundLight
  const categoryNames = new Map(categories.map((category) => [category.id, category.name]))
  const brandNames = new Map(brands.map((brand) => [brand.id, brand.name]))

  return (
    <StorefrontLayout backgroundImage={background}>
      <SiteHeader
        authenticated={authenticated}
        username={username}
        onLogin={login}
        onLogout={logout}
        theme={theme}
        onThemeChange={setTheme}
        cartItems={cartItems}
        cartError={cartError}
        onIncreaseCartItem={(productId) => void requestCart('POST', '/cart/items', { productId, quantity: 1 })}
        onDecreaseCartItem={(productId) => {
          const item = cartItems.find(({ product }) => product.id === productId)
          if (!item) return
          if (item.quantity <= 1) {
            void requestCart('DELETE', `/cart/items/${productId}`)
          } else {
            void requestCart('PUT', `/cart/items/${productId}`, { quantity: item.quantity - 1 })
          }
        }}
        onRemoveCartItem={(productId) => void requestCart('DELETE', `/cart/items/${productId}`)}
        onClearCart={() => void requestCart('DELETE', '/cart')}
        onProcessOrder={() => void processOrder()}
      />
      <section className="mx-auto w-full max-w-7xl py-10" aria-labelledby="catalog-title">
        <div className="mb-8">
          <p className="text-xs font-extrabold uppercase tracking-[0.2em] text-primary">The collection</p>
          <h1 id="catalog-title" className="mt-2 text-4xl font-medium text-base-content sm:text-5xl">Our products</h1>
          <p className="mt-3 max-w-xl text-base-content/60">Find something made for your everyday.</p>
        </div>
        <form className="mb-8 grid grid-cols-1 gap-4 rounded-box border border-base-content/10 bg-base-100/30 p-5 backdrop-blur-md sm:grid-cols-2 lg:grid-cols-6" onSubmit={applyFilters}>
          <label className="form-control">
            <span className="label-text mb-2">Category</span>
            <select
              className="select select-bordered w-full"
              value={draftFilters.categoryId}
              onChange={(event) => setDraftFilters({ ...draftFilters, categoryId: event.target.value })}
            >
              <option value="">All categories</option>
              {categories.filter((category) => category.active).map((category) => (
                <option key={category.id} value={category.id}>{category.name}</option>
              ))}
            </select>
          </label>
          <label className="form-control">
            <span className="label-text mb-2">Brand</span>
            <select
              className="select select-bordered w-full"
              value={draftFilters.brandId}
              onChange={(event) => setDraftFilters({ ...draftFilters, brandId: event.target.value })}
            >
              <option value="">All brands</option>
              {brands.filter((brand) => brand.active).map((brand) => (
                <option key={brand.id} value={brand.id}>{brand.name}</option>
              ))}
            </select>
          </label>
          <label className="form-control">
            <span className="label-text mb-2">Min. price</span>
            <input
              className="input input-bordered w-full"
              type="number"
              min="0"
              step="0.01"
              value={draftFilters.minPrice}
              onChange={(event) => setDraftFilters({ ...draftFilters, minPrice: event.target.value })}
            />
          </label>
          <label className="form-control">
            <span className="label-text mb-2">Max. price</span>
            <input
              className="input input-bordered w-full"
              type="number"
              min="0"
              step="0.01"
              value={draftFilters.maxPrice}
              onChange={(event) => setDraftFilters({ ...draftFilters, maxPrice: event.target.value })}
            />
          </label>
          <label className="form-control sm:col-span-2">
            <span className="label-text mb-2">Keywords</span>
            <input
              className="input input-bordered w-full"
              type="search"
              value={draftFilters.keywordsString}
              onChange={(event) => setDraftFilters({ ...draftFilters, keywordsString: event.target.value })}
            />
          </label>
          <div className="flex items-end gap-3 sm:col-span-2 lg:col-span-6">
            <button className="btn btn-primary" type="submit">Apply filters</button>
            <button className="btn btn-ghost" type="button" onClick={clearFilters}>Clear</button>
          </div>
        </form>
        {loading && (
          <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3" aria-busy="true">
            {Array.from({ length: 6 }, (_, index) => <ProductCardSkeleton key={index} />)}
          </div>
        )}
        {error && <p className="py-10 text-center text-error" role="alert">{error}</p>}
        {!loading && !error && products.length === 0 && <p className="py-10 text-center text-base-content/60">No products are available right now.</p>}
        {!loading && !error && products.length > 0 && (
          <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3">
            {products.map((product) => (
              <ProductCard
                key={product.id}
                product={product}
                categoryName={categoryNames.get(product.categoryId)}
                brandName={product.brandId === null ? undefined : brandNames.get(product.brandId)}
                onSelect={() => setSelectedProduct(product)}
              />
            ))}
          </div>
        )}
        {!loading && !error && totalPages > 1 && (
          <Pagination
            page={page}
            totalPages={totalPages}
            onPrevious={() => changePage(Math.max(1, page - 1))}
            onNext={() => changePage(Math.min(totalPages, page + 1))}
          />
        )}
      </section>
      {selectedProduct && (
        <ProductDetailsDialog
          product={selectedProduct}
          categoryName={categoryNames.get(selectedProduct.categoryId)}
          brandName={selectedProduct.brandId === null ? undefined : brandNames.get(selectedProduct.brandId)}
          onClose={() => setSelectedProduct(null)}
          onAddToCart={(quantity) => {
            if (!authenticated) {
              setCartError('Log in to save items between sessions.')
              void keycloak.login({ redirectUri: window.location.href })
              return
            }
            void requestCart('POST', '/cart/items', { productId: selectedProduct.id, quantity })
              .then((succeeded) => {
                if (succeeded) setSelectedProduct(null)
              })
          }}
        />
      )}
      {checkoutOpen && (
        <CheckoutDialog
          cartItems={cartItems}
          deliveryDetails={deliveryDetails}
          profileLoading={profileLoading}
          profileError={profileError}
          checkoutError={checkoutError}
          submitting={false}
          onDeliveryDetailsChange={setDeliveryDetails}
          onSubmit={() => void submitOrder()}
          onClose={() => setCheckoutOpen(false)}
        />
      )}
    </StorefrontLayout>
  )
}

export default ProductsPage
