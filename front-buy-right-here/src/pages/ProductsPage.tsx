import { useCallback, useEffect, useState, type FormEvent } from 'react'
import Keycloak from 'keycloak-js'
import backgroundDark from '../assets/backgroundDark.webp'
import backgroundLight from '../assets/backgroundLight.webp'
import Pagination from '../components/Pagination'
import ProductCard, { ProductCardSkeleton, type Product } from '../components/ProductCard'
import SiteHeader from '../components/SiteHeader'
import StorefrontLayout from '../layouts/StorefrontLayout'
import { getInitialTheme, saveTheme, type Theme } from '../theme'

type CatalogFilters = {
  category: string
  brand: string
  minPrice: string
  maxPrice: string
  keywordsString: string
}

const emptyFilters: CatalogFilters = {
  category: '',
  brand: '',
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

function ProductsPage() {
  const [theme, setTheme] = useState<Theme>(getInitialTheme)
  const [products, setProducts] = useState<Product[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [authenticated, setAuthenticated] = useState(false)
  const [page, setPage] = useState(1)
  const [totalCount, setTotalCount] = useState(0)
  const [filters, setFilters] = useState<CatalogFilters>(emptyFilters)
  const [draftFilters, setDraftFilters] = useState<CatalogFilters>(emptyFilters)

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

  useEffect(() => {
    void keycloak.init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false })
      .then((isAuthenticated) => {
        setAuthenticated(isAuthenticated)
        void loadProducts(1, emptyFilters)
      })
      .catch(() => {
        setError('The Keycloak session could not be initialized')
        setLoading(false)
      })
  }, [loadProducts])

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
  const username = keycloak.tokenParsed?.preferred_username ?? keycloak.tokenParsed?.name ?? keycloak.tokenParsed?.email
  const totalPages = Math.max(1, Math.ceil(totalCount / pageSize))
  const background = theme === 'dark' ? backgroundDark : backgroundLight

  return (
    <StorefrontLayout backgroundImage={background}>
      <SiteHeader
        authenticated={authenticated}
        username={username}
        onLogin={login}
        onLogout={logout}
        theme={theme}
        onThemeChange={setTheme}
      />
      <section className="mx-auto w-full max-w-7xl py-10" aria-labelledby="catalog-title">
        <div className="mb-8">
          <p className="text-xs font-extrabold uppercase tracking-[0.2em] text-primary">The collection</p>
          <h1 id="catalog-title" className="mt-2 text-4xl font-medium text-base-content sm:text-5xl">Our products</h1>
          <p className="mt-3 max-w-xl text-base-content/60">Find something made for your everyday.</p>
        </div>
        <form className="mb-8 grid grid-cols-1 gap-4 rounded-box border border-base-content/10 bg-base-100/30 p-5 backdrop-blur-md sm:grid-cols-2 lg:grid-cols-6" onSubmit={applyFilters}>
          <label className="form-control">
            <span className="label-text mb-2">Category ID</span>
            <input
              className="input input-bordered w-full"
              type="number"
              min="0"
              value={draftFilters.category}
              onChange={(event) => setDraftFilters({ ...draftFilters, category: event.target.value })}
            />
          </label>
          <label className="form-control">
            <span className="label-text mb-2">Brand</span>
            <input
              className="input input-bordered w-full"
              type="search"
              value={draftFilters.brand}
              onChange={(event) => setDraftFilters({ ...draftFilters, brand: event.target.value })}
            />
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
            {products.map((product) => <ProductCard key={product.id} product={product} />)}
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
    </StorefrontLayout>
  )
}

export default ProductsPage
