import { useEffect, useState } from 'react'
import { apiDelete, apiGet, apiPost, apiPut } from '../api/client'

function CartView({ cartId, cart, onCartUpdated, onBackToMenu, onOrderPlaced }) {
  const [error, setError] = useState('')
  const [busyItemId, setBusyItemId] = useState(null)

  // Place-order sub-step: clicking "Place Order" reveals a mobile-number
  // form in place of the normal cart actions, instead of a separate view.
  const [placingOrder, setPlacingOrder] = useState(false)
  const [mobileNumber, setMobileNumber] = useState('')
  const [mobileError, setMobileError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState('')

  // Refresh once on entering this screen, so it reflects the latest
  // backend state even if nothing has changed it via this component yet.
  useEffect(() => {
    apiGet(`/carts/${cartId}`)
      .then(onCartUpdated)
      .catch((err) => setError(err.message))
  }, [cartId, onCartUpdated])

  async function changeQuantity(item, newQuantity) {
    setBusyItemId(item.itemId)
    setError('')
    try {
      const updated =
        newQuantity <= 0
          ? await apiDelete(`/carts/${cartId}/items/${item.itemId}`)
          : await apiPut(`/carts/${cartId}/items/${item.itemId}`, { quantity: newQuantity })
      onCartUpdated(updated)
    } catch (err) {
      setError(err.message)
    } finally {
      setBusyItemId(null)
    }
  }

  async function removeItem(item) {
    setBusyItemId(item.itemId)
    setError('')
    try {
      const updated = await apiDelete(`/carts/${cartId}/items/${item.itemId}`)
      onCartUpdated(updated)
    } catch (err) {
      setError(err.message)
    } finally {
      setBusyItemId(null)
    }
  }

  function cancelPlaceOrder() {
    setPlacingOrder(false)
    setMobileNumber('')
    setMobileError('')
    setSubmitError('')
  }

  async function confirmPlaceOrder() {
    if (submitting) return // guard against duplicate submissions

    const trimmed = mobileNumber.trim()
    if (!/^\d{10}$/.test(trimmed)) {
      setMobileError('Enter a valid 10-digit mobile number')
      return
    }
    setMobileError('')
    setSubmitError('')
    setSubmitting(true)
    try {
      const order = await apiPost(`/carts/${cartId}/place-order`, { customerMobileNumber: trimmed })
      onOrderPlaced(order)
    } catch (err) {
      setSubmitError(err.message)
      setSubmitting(false)
    }
  }

  if (!cart) {
    return <p>Loading cart…</p>
  }

  return (
    <div className="cart-view">
      <h1>Your Cart</h1>
      {error && <p className="error">{error}</p>}

      {cart.items.length === 0 ? (
        <p>Your cart is empty.</p>
      ) : (
        <table className="cart-table">
          <thead>
            <tr>
              <th>Item</th>
              <th>Unit Price</th>
              <th>Quantity</th>
              <th>Subtotal</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {cart.items.map((item) => (
              <tr key={item.itemId}>
                <td>{item.productName}</td>
                <td>₹{item.unitPrice.toFixed(2)}</td>
                <td>
                  <div className="qty-control">
                    <button
                      onClick={() => changeQuantity(item, item.quantity - 1)}
                      disabled={busyItemId === item.itemId || placingOrder}
                    >
                      −
                    </button>
                    <span>{item.quantity}</span>
                    <button
                      onClick={() => changeQuantity(item, item.quantity + 1)}
                      disabled={busyItemId === item.itemId || placingOrder}
                    >
                      +
                    </button>
                  </div>
                </td>
                <td>₹{item.subtotal.toFixed(2)}</td>
                <td>
                  <button
                    className="remove-btn"
                    onClick={() => removeItem(item)}
                    disabled={busyItemId === item.itemId || placingOrder}
                  >
                    Remove
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <div className="cart-total">Total: ₹{cart.total.toFixed(2)}</div>

      {!placingOrder ? (
        <div className="cart-actions">
          <button className="secondary-btn" onClick={onBackToMenu}>
            ← Back to Menu
          </button>
          <button
            className="place-order-btn"
            onClick={() => setPlacingOrder(true)}
            disabled={cart.items.length === 0}
          >
            Place Order
          </button>
        </div>
      ) : (
        <div className="mobile-panel">
          <label htmlFor="mobileNumber">Enter your mobile number to place the order</label>
          <input
            id="mobileNumber"
            type="tel"
            inputMode="numeric"
            maxLength={10}
            value={mobileNumber}
            onChange={(e) => setMobileNumber(e.target.value)}
            disabled={submitting}
            placeholder="10-digit mobile number"
          />
          {mobileError && <p className="error">{mobileError}</p>}
          {submitError && <p className="error">{submitError}</p>}

          <div className="cart-actions">
            <button className="secondary-btn" onClick={cancelPlaceOrder} disabled={submitting}>
              Cancel
            </button>
            <button className="place-order-btn" onClick={confirmPlaceOrder} disabled={submitting}>
              {submitting ? 'Placing Order…' : 'Confirm & Place Order'}
            </button>
          </div>
        </div>
      )}
    </div>
  )
}

export default CartView
