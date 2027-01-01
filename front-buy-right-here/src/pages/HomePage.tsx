import { useEffect, useState } from 'react'
import Keycloak from 'keycloak-js'
import backgroundDark from '../assets/backgroundDark.webp'
import backgroundLight from '../assets/backgroundLight.webp'
import heroDark from '../assets/heroDark.webp'
import heroLight from '../assets/heroLight.webp'
import HeroBanner from '../components/HeroBanner'
import SiteHeader from '../components/SiteHeader'
import StorefrontLayout from '../layouts/StorefrontLayout'
import { openKeycloakProfile } from '../keycloakProfile'
import { getInitialTheme, saveTheme, type Theme } from '../theme'
import { useCart } from '../useCart'

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8081',
  realm: import.meta.env.VITE_KEYCLOAK_REALM ?? 'buy-right-here',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? 'frontend',
})

function HomePage() {
  const [theme, setTheme] = useState<Theme>(getInitialTheme)
  const [authenticated, setAuthenticated] = useState(false)
  const { cartItems, cartError, requestCart } = useCart(keycloak)

  useEffect(() => {
    document.documentElement.dataset.theme = theme
    saveTheme(theme)
  }, [theme])

  useEffect(() => {
    void keycloak
      .init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false })
      .then(async (isAuthenticated) => {
        setAuthenticated(isAuthenticated)
        if (isAuthenticated) await requestCart('GET', '/cart')
      })
      .catch(() => {
        setAuthenticated(false)
      })
  }, [requestCart])

  const username =
    keycloak.tokenParsed?.preferred_username ??
    keycloak.tokenParsed?.name ??
    keycloak.tokenParsed?.email
  const login = () => {
    void keycloak.login({ redirectUri: window.location.href })
  }

  const logout = () => {
    void keycloak.logout({ redirectUri: window.location.origin })
  }
  const heroBackground = theme === 'dark' ? heroDark : heroLight
  const background = theme === 'dark' ? backgroundDark : backgroundLight

  return (
    <StorefrontLayout showFooter={false} backgroundImage={background}>
      <SiteHeader
        authenticated={authenticated}
        username={username}
        onLogin={login}
        onLogout={logout}
        onEditProfile={() => openKeycloakProfile(keycloak)}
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
      />
      <HeroBanner backgroundImage={heroBackground} />
    </StorefrontLayout>
  )
}

export default HomePage
