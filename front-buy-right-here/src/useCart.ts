import { useCallback, useState } from 'react'
import type Keycloak from 'keycloak-js'
import type { CartItem } from './components/ProductCard'
import type { StockLabel } from './types/StockLabel'

const apiUrl = import.meta.env.VITE_API_URL ?? '/api'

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

export function useCart(keycloak: Keycloak) {
  const [cartItems, setCartItems] = useState<CartItem[]>([])
  const [cartError, setCartError] = useState<string | null>(null)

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
  }, [keycloak])

  return { cartItems, cartError, requestCart, setCartError }
}
