import { useCallback, useEffect, useState } from 'react'
import Keycloak from 'keycloak-js'
import backgroundDark from '../assets/backgroundDark.webp'
import backgroundLight from '../assets/backgroundLight.webp'
import Pagination from '../components/Pagination'
import ProductCard, { ProductCardSkeleton, type Product } from '../components/ProductCard'
import SiteHeader from '../components/SiteHeader'
import StorefrontLayout from '../layouts/StorefrontLayout'
import { getInitialTheme, saveTheme, type Theme } from '../theme'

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

  useEffect(() => {
    document.documentElement.dataset.theme = theme
    saveTheme(theme)
  }, [theme])

  const loadProducts = useCallback(async (requestedPage: number) => {
    setLoading(true)
    setError(null)
    try {
      const response = await fetch(`${apiUrl}/products?offset=${(requestedPage - 1) * pageSize}&limit=${pageSize}`, {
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
        void loadProducts(1)
      })
      .catch(() => {
        setError('The Keycloak session could not be initialized')
        setLoading(false)
      })
  }, [loadProducts])

  const changePage = (requestedPage: number) => {
    if (requestedPage === page) return
    setPage(requestedPage)
    void loadProducts(requestedPage)
    window.scrollTo({ top: 0, behavior: 'smooth' })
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
