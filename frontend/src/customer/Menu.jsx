import { useEffect, useState } from 'react'
import { apiGet, apiPost } from '../api/client'

// Shows the product's image; falls back to a plain placeholder box if
// imageUrl is missing/empty, or if the URL fails to actually load.
function ProductImage({ imageUrl, name }) {
  const [failed, setFailed] = useState(false)

  if (!imageUrl || failed) {
    return <div className="product-image-placeholder">No Image</div>
  }

  return (
    <img
      src={imageUrl}
      alt={name}
      className="product-image"
      onError={() => setFailed(true)}
    />
  )
}

function Menu({ cartId, onCartUpdated }) {
  const [categories, setCategories] = useState([])
  const [products, setProducts] = useState([])
  const [error, setError] = useState('')
  const [addingId, setAddingId] = useState(null)

  useEffect(() => {
    Promise.all([apiGet('/categories'), apiGet('/products')])
      .then(([categoriesData, productsData]) => {
        setCategories(categoriesData)
        // Customer-facing menu shows available products only.
        setProducts(productsData.filter((product) => product.available))
      })
      .catch((err) => setError(err.message))
  }, [])

  async function handleAdd(productId) {
    setAddingId(productId)
    try {
      const cart = await apiPost(`/carts/${cartId}/items`, { productId, quantity: 1 })
      onCartUpdated(cart)
    } catch (err) {
      setError(err.message)
    } finally {
      setAddingId(null)
    }
  }

  if (error) {
    return <p className="error">{error}</p>
  }

  const categoriesWithProducts = categories
    .map((category) => ({
      category,
      items: products.filter((product) => product.categoryId === category.id),
    }))
    .filter((group) => group.items.length > 0)

  if (categoriesWithProducts.length === 0) {
    return <p>No items available right now.</p>
  }

  return (
    <div className="menu">
      {categoriesWithProducts.map(({ category, items }) => (
        <section key={category.id} className="menu-category">
          <h2>{category.name}</h2>
          <div className="product-grid">
            {items.map((product) => (
              <div key={product.id} className="product-card">
                <ProductImage imageUrl={product.imageUrl} name={product.name} />
                <div className="product-name">{product.name}</div>
                <div className="product-price">₹{product.price.toFixed(2)}</div>
                <button onClick={() => handleAdd(product.id)} disabled={addingId === product.id}>
                  {addingId === product.id ? 'Adding…' : 'Add'}
                </button>
              </div>
            ))}
          </div>
        </section>
      ))}
    </div>
  )
}

export default Menu
