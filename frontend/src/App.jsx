import CustomerApp from './customer/CustomerApp'
import RestaurantApp from './restaurant/RestaurantApp'
import './App.css'

// Minimal path-based switch between the two sections - no router library.
// "/restaurant" (and anything under it) shows the staff app; everything
// else shows the customer kiosk. Plain <a> links do a full navigation,
// which is fine for two independent, rarely-switched-between sections.
function App() {
  const isRestaurantSection = window.location.pathname.startsWith('/restaurant')

  return (
    <div className="app">
      <nav className="top-nav">
        <a href="/">Customer Kiosk</a>
        <a href="/restaurant">Restaurant App</a>
      </nav>

      {isRestaurantSection ? <RestaurantApp /> : <CustomerApp />}
    </div>
  )
}

export default App
