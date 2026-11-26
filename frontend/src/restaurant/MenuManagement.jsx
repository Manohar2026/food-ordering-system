import { useEffect, useState } from 'react'
import { apiDelete, apiGet, apiPatch, apiPost, apiPut } from '../api/client'
import CategoryManager from './CategoryManager'
import ProductManager from './ProductManager'

function MenuManagement() {
  const [categories, setCategories] = useState([])
  const [products, setProducts] = useState([])
  const [error, setError] = useState('')
  const [loaded, setLoaded] = useState(false)

  // Shared by the mount effect and refresh() below, so the actual API
  // calls exist in exactly one place; only the state-setting differs.
  function loadMenuData() {
    return Promise.all([apiGet('/categories'), apiGet('/products')])
  }

  async function refresh() {
    try {
      const [categoriesData, productsData] = await loadMenuData()
      setCategories(categoriesData)
      setProducts(productsData)
      setError('')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoaded(true)
    }
  }

  useEffect(() => {
    loadMenuData()
      .then(([categoriesData, productsData]) => {
        setCategories(categoriesData)
        setProducts(productsData)
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoaded(true))
  }, [])

  // Every mutation re-fetches both lists afterward, so the table/list
  // shown to staff always reflects the backend's current state.
  async function createCategory(name) {
    const createdCategory = await apiPost('/categories', { name })
    setCategories((currentCategories) => [...currentCategories, createdCategory])
    setError('')
    return createdCategory
  }

  async function updateCategory(id, name) {
    const updatedCategory = await apiPut(`/categories/${id}`, { name })
    setCategories((currentCategories) =>
      currentCategories.map((category) => (category.id === id ? updatedCategory : category)),
    )
    setError('')
    return updatedCategory
  }

  async function deleteCategory(id) {
    await apiDelete(`/categories/${id}`)
    setCategories((currentCategories) => currentCategories.filter((category) => category.id !== id))
    setError('')
  }

  async function createProduct(payload) {
    await apiPost('/products', payload)
    await refresh()
  }

  async function updateProduct(id, payload) {
    await apiPut(`/products/${id}`, payload)
    await refresh()
  }

  async function deleteProduct(id) {
    await apiDelete(`/products/${id}`)
    await refresh()
  }

  async function toggleAvailability(id, available) {
    await apiPatch(`/products/${id}/availability`, { available })
    await refresh()
  }

  if (!loaded) {
    return <p>Loading menu management…</p>
  }

  return (
    <div className="menu-management">
      {error && <p className="error">{error}</p>}
      <CategoryManager
        categories={categories}
        onCreate={createCategory}
        onUpdate={updateCategory}
        onDelete={deleteCategory}
      />
      <ProductManager
        categories={categories}
        products={products}
        onCreate={createProduct}
        onUpdate={updateProduct}
        onDelete={deleteProduct}
        onToggleAvailability={toggleAvailability}
      />
    </div>
  )
}

export default MenuManagement
