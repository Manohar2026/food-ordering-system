import { useEffect, useState } from 'react'
import { apiGet, apiPatch } from '../api/client'

// Mirrors the backend's fixed lifecycle (OrderService.nextStatus). The
// backend is still the source of truth and validates every transition -
// this map just decides which single "next" button to offer.
const NEXT_STATUS = {
  PLACED: 'PREPARING',
  PREPARING: 'READY',
  READY: 'COMPLETED',
  COMPLETED: null,
}

function OrderDetail({ orderId, onBack }) {
  const [order, setOrder] = useState(null)
  const [error, setError] = useState('')
  const [updating, setUpdating] = useState(false)

  useEffect(() => {
    apiGet(`/orders/${orderId}`)
      .then(setOrder)
      .catch((err) => setError(err.message))
  }, [orderId])

  async function advanceStatus() {
    const next = NEXT_STATUS[order.status]
    if (!next || updating) return
    setUpdating(true)
    setError('')
    try {
      const updated = await apiPatch(`/orders/${orderId}/status`, { status: next })
      setOrder(updated)
    } catch (err) {
      setError(err.message)
      // Another staff view may have already changed the status - resync
      // with the backend so the button offered here stays accurate.
      apiGet(`/orders/${orderId}`)
        .then(setOrder)
        .catch(() => {})
    } finally {
      setUpdating(false)
    }
  }

  if (error && !order) {
    return (
      <div className="cart-view">
        <button className="secondary-btn" onClick={onBack}>
          ← Back to Orders
        </button>
        <p className="error">{error}</p>
      </div>
    )
  }

  if (!order) {
    return <p>Loading order…</p>
  }

  const next = NEXT_STATUS[order.status]

  return (
    <div className="cart-view">
      <button className="secondary-btn" onClick={onBack}>
        ← Back to Orders
      </button>

      <h2>Order {order.orderNumber}</h2>
      <p>Mobile: {order.customerMobileNumber}</p>
      <p>
        Status: <strong>{order.status}</strong>
      </p>
      {error && <p className="error">{error}</p>}

      <table className="cart-table">
        <thead>
          <tr>
            <th>Item</th>
            <th>Unit Price</th>
            <th>Quantity</th>
            <th>Subtotal</th>
          </tr>
        </thead>
        <tbody>
          {order.items.map((item, index) => (
            <tr key={index}>
              <td>{item.productName}</td>
              <td>₹{item.unitPrice.toFixed(2)}</td>
              <td>{item.quantity}</td>
              <td>₹{item.subtotal.toFixed(2)}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <div className="cart-total">Total: ₹{order.totalAmount.toFixed(2)}</div>

      <div className="cart-actions">
        {next ? (
          <button className="place-order-btn" onClick={advanceStatus} disabled={updating}>
            {updating ? 'Updating…' : `Mark as ${next}`}
          </button>
        ) : (
          <p>Order completed.</p>
        )}
      </div>
    </div>
  )
}

export default OrderDetail
