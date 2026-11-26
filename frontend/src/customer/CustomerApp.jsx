import { useEffect, useRef, useState } from 'react'
import { apiPost } from '../api/client'
import Menu from './Menu'
import CartView from './CartView'
import OrderConfirmation from './OrderConfirmation'

// A single cart is created for this kiosk session as soon as the app
// loads. CustomerApp keeps the full cart (from the backend's CartResponse)
// in state and passes it down; every mutating cart call already returns
// the updated cart, so that response is used directly instead of a
// separate re-fetch.
function CustomerApp() {
  const [cartId, setCartId] = useState(null)
  const [cart, setCart] = useState(null)
  const [view, setView] = useState('menu') // 'menu' | 'cart' | 'confirmation'
  const [order, setOrder] = useState(null)
  const [error, setError] = useState('')

  // POST /carts creates a new resource, so it isn't safe to fire twice.
  // React 18+ StrictMode intentionally double-invokes mount effects in
  // development to surface exactly this kind of non-idempotent side
  // effect; the ref (not component state) persists across that
  // simulated double-invoke, so it reliably guards a one-time action.
  const cartCreationStarted = useRef(false)

  useEffect(() => {
    if (cartCreationStarted.current) return
    cartCreationStarted.current = true

    apiPost('/carts', {})
      .then((created) => {
        setCartId(created.cartId)
        setCart(created)
      })
      .catch((err) => setError(err.message))
  }, [])

  function handleOrderPlaced(placedOrder) {
    setOrder(placedOrder)
    setView('confirmation')
  }

  if (error) {
    return (
      <div className="page">
        <p className="error">Could not start a cart: {error}</p>
      </div>
    )
  }

  if (!cartId) {
    return (
      <div className="page">
        <p>Loading menu…</p>
      </div>
    )
  }

  // The customer's interaction ends at the confirmation screen - no cart
  // bar, no way back into the (now server-side-cleared) cart.
  if (view === 'confirmation') {
    return (
      <div className="page">
        <OrderConfirmation order={order} />
      </div>
    )
  }

  const itemCount = cart ? cart.items.reduce((sum, item) => sum + item.quantity, 0) : 0
  const total = cart ? cart.total : 0

  return (
    <div className="page">
      {view === 'menu' ? (
        <>
          <h1>Menu</h1>
          <Menu cartId={cartId} onCartUpdated={setCart} />
        </>
      ) : (
        <CartView
          cartId={cartId}
          cart={cart}
          onCartUpdated={setCart}
          onBackToMenu={() => setView('menu')}
          onOrderPlaced={handleOrderPlaced}
        />
      )}

      <button className="cart-bar" onClick={() => setView(view === 'menu' ? 'cart' : 'menu')}>
        Cart: {itemCount} item(s) · ₹{total.toFixed(2)}
        {view === 'menu' ? ' — View Cart' : ' — Back to Menu'}
      </button>
    </div>
  )
}

export default CustomerApp
