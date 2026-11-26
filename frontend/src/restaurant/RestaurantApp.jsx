import { useState } from 'react'
import OrderList from './OrderList'
import OrderDetail from './OrderDetail'
import MenuManagement from './MenuManagement'

function RestaurantApp() {
  const [section, setSection] = useState('orders') // 'orders' | 'menu'
  const [view, setView] = useState('list') // 'list' | 'detail' (orders section only)
  const [selectedOrderId, setSelectedOrderId] = useState(null)

  function openOrder(orderId) {
    setSelectedOrderId(orderId)
    setView('detail')
  }

  function backToList() {
    setView('list')
    setSelectedOrderId(null)
  }

  function goToSection(next) {
    setSection(next)
    setView('list')
    setSelectedOrderId(null)
  }

  return (
    <div className="page">
      <h1>Restaurant App</h1>

      <div className="section-tabs">
        <button
          className={section === 'orders' ? 'tab-active' : 'secondary-btn'}
          onClick={() => goToSection('orders')}
        >
          Orders
        </button>
        <button
          className={section === 'menu' ? 'tab-active' : 'secondary-btn'}
          onClick={() => goToSection('menu')}
        >
          Menu Management
        </button>
      </div>

      {section === 'orders' ? (
        view === 'list' ? (
          <OrderList onSelectOrder={openOrder} />
        ) : (
          <OrderDetail orderId={selectedOrderId} onBack={backToList} />
        )
      ) : (
        <MenuManagement />
      )}
    </div>
  )
}

export default RestaurantApp
