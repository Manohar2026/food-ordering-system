import { useState } from 'react'

// Shared by both "Add Product" and "Edit Product" - only the submit
// handler and initial values differ.
function ProductForm({ categories, initialValues, submitLabel, onSubmit, onCancel }) {
  const [name, setName] = useState(initialValues?.name ?? '')
  const [price, setPrice] = useState(initialValues?.price != null ? String(initialValues.price) : '')
  const [categoryId, setCategoryId] = useState(
    initialValues?.categoryId != null ? String(initialValues.categoryId) : ''
  )
  const [imageUrl, setImageUrl] = useState(initialValues?.imageUrl ?? '')
  const [submitting, setSubmitting] = useState(false)
  const [formError, setFormError] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    if (submitting) return
    if (!name.trim() || !price || !categoryId) {
      setFormError('Name, price, and category are required')
      return
    }
    setFormError('')
    setSubmitting(true)
    try {
      await onSubmit({
        name: name.trim(),
        price: Number(price),
        categoryId: Number(categoryId),
        imageUrl: imageUrl.trim() || null,
      })
    } catch (err) {
      setFormError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="product-form" onSubmit={handleSubmit}>
      {formError && <p className="error">{formError}</p>}

      <label>
        Name
        <input value={name} onChange={(e) => setName(e.target.value)} disabled={submitting} />
      </label>

      <label>
        Price
        <input
          type="number"
          min="0.01"
          step="0.01"
          value={price}
          onChange={(e) => setPrice(e.target.value)}
          disabled={submitting}
        />
      </label>

      <label>
        Category
        <select value={categoryId} onChange={(e) => setCategoryId(e.target.value)} disabled={submitting}>
          <option value="">Select a category</option>
          {categories.map((category) => (
            <option key={category.id} value={category.id}>
              {category.name}
            </option>
          ))}
        </select>
      </label>

      <label>
        Image URL (optional)
        <input
          value={imageUrl}
          onChange={(e) => setImageUrl(e.target.value)}
          placeholder="https://..."
          disabled={submitting}
        />
      </label>

      <div className="cart-actions">
        <button type="button" className="secondary-btn" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
        <button type="submit" className="place-order-btn" disabled={submitting}>
          {submitting ? 'Saving…' : submitLabel}
        </button>
      </div>
    </form>
  )
}

function ProductManager({ categories, products, onCreate, onUpdate, onDelete, onToggleAvailability }) {
  const [filterCategoryId, setFilterCategoryId] = useState('')
  const [showCreateForm, setShowCreateForm] = useState(false)
  const [editingProduct, setEditingProduct] = useState(null)
  const [rowError, setRowError] = useState('')
  const [busyProductId, setBusyProductId] = useState(null)

  const filteredProducts = filterCategoryId
    ? products.filter((product) => product.categoryId === Number(filterCategoryId))
    : products

  async function handleDelete(product) {
    setBusyProductId(product.id)
    setRowError('')
    try {
      await onDelete(product.id)
    } catch (err) {
      setRowError(err.message)
    } finally {
      setBusyProductId(null)
    }
  }

  async function handleToggle(product) {
    setBusyProductId(product.id)
    setRowError('')
    try {
      await onToggleAvailability(product.id, !product.available)
    } catch (err) {
      setRowError(err.message)
    } finally {
      setBusyProductId(null)
    }
  }

  return (
    <section className="manager-section">
      <h2>Products</h2>
      {rowError && <p className="error">{rowError}</p>}

      <div className="product-manager-toolbar">
        <label>
          Filter by category:{' '}
          <select value={filterCategoryId} onChange={(e) => setFilterCategoryId(e.target.value)}>
            <option value="">All categories</option>
            {categories.map((category) => (
              <option key={category.id} value={category.id}>
                {category.name}
              </option>
            ))}
          </select>
        </label>
        <button
          className="place-order-btn"
          onClick={() => {
            setShowCreateForm(true)
            setEditingProduct(null)
          }}
        >
          + Add Product
        </button>
      </div>

      {showCreateForm && (
        <ProductForm
          categories={categories}
          submitLabel="Create Product"
          onSubmit={async (payload) => {
            await onCreate(payload)
            setShowCreateForm(false)
          }}
          onCancel={() => setShowCreateForm(false)}
        />
      )}

      {editingProduct && (
        <ProductForm
          categories={categories}
          initialValues={editingProduct}
          submitLabel="Save Changes"
          onSubmit={async (payload) => {
            await onUpdate(editingProduct.id, payload)
            setEditingProduct(null)
          }}
          onCancel={() => setEditingProduct(null)}
        />
      )}

      {filteredProducts.length === 0 ? (
        <p>No products {filterCategoryId ? 'in this category' : 'yet'}.</p>
      ) : (
        <table className="cart-table">
          <thead>
            <tr>
              <th>Image</th>
              <th>Category</th>
              <th>Name</th>
              <th>Price</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {filteredProducts.map((product) => (
              <tr key={product.id}>
                <td>
                  {product.imageUrl ? (
                    <img src={product.imageUrl} alt={product.name} className="product-thumb" />
                  ) : (
                    <div className="product-thumb-placeholder">No Image</div>
                  )}
                </td>
                <td>{product.categoryName}</td>
                <td>{product.name}</td>
                <td>₹{product.price.toFixed(2)}</td>
                <td>{product.available ? 'Available' : 'Unavailable'}</td>
                <td className="row-actions">
                  <button
                    className="secondary-btn"
                    onClick={() => {
                      setEditingProduct(product)
                      setShowCreateForm(false)
                    }}
                  >
                    Edit
                  </button>
                  <button
                    className="secondary-btn"
                    onClick={() => handleToggle(product)}
                    disabled={busyProductId === product.id}
                  >
                    {product.available ? 'Mark Unavailable' : 'Mark Available'}
                  </button>
                  <button
                    className="remove-btn"
                    onClick={() => handleDelete(product)}
                    disabled={busyProductId === product.id}
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}

export default ProductManager
