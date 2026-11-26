import { useEffect, useState } from 'react'
import { apiGet } from '../api/client'

function formatTime(value) {
  if (!value) return ''
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString()
}

function OrderList({ onSelectOrder }) {
  const [orders, setOrders] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    apiGet('/orders')
      .then(setOrders)
      .catch((err) => setError(err.message))
  }, [])

  if (error) {
    return <p className="error">{error}</p>
  }

  if (orders.length === 0) {
    return <p>No orders yet.</p>
  }

  return (
    <table className="cart-table">
      <thead>
        <tr>
          <th>Order #</th>
          <th>Mobile</th>
          <th>Total</th>
          <th>Status</th>
          <th>Created</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {orders.map((order) => (
          <tr key={order.orderId}>
            <td>{order.orderNumber}</td>
            <td>{order.customerMobileNumber}</td>
            <td>₹{order.totalAmount.toFixed(2)}</td>
            <td>{order.status}</td>
            <td>{formatTime(order.createdAt)}</td>
            <td>
              <button className="secondary-btn" onClick={() => onSelectOrder(order.orderId)}>
                View
              </button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

export default OrderList
