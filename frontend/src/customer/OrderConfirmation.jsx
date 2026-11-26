function OrderConfirmation({ order }) {
  if (!order) {
    return <p>Order placed.</p>
  }

  return (
    <div className="order-confirmation">
      <h1>Thank you!</h1>
      <p className="order-number-label">Your order number is</p>
      <div className="order-number">{order.orderNumber}</div>
      <p>We&apos;ll use {order.customerMobileNumber} if we need to reach you.</p>

      {order.items && order.items.length > 0 && (
        <div className="order-summary">
          <h2>Order Summary</h2>
          <table className="cart-table">
            <thead>
              <tr>
                <th>Item</th>
                <th>Qty</th>
                <th>Subtotal</th>
              </tr>
            </thead>
            <tbody>
              {order.items.map((item, index) => (
                <tr key={index}>
                  <td>{item.productName}</td>
                  <td>{item.quantity}</td>
                  <td>₹{item.subtotal.toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="cart-total">Total: ₹{order.totalAmount.toFixed(2)}</div>
        </div>
      )}
    </div>
  )
}

export default OrderConfirmation
