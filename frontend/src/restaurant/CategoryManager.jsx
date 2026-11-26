import { useState } from 'react'

function CategoryManager({ categories, onCreate, onUpdate, onDelete }) {
  const [name, setName] = useState('')
  const [editingId, setEditingId] = useState(null)
  const [editingName, setEditingName] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [formError, setFormError] = useState('')

  async function handleCreate(e) {
    e.preventDefault()
    if (!name.trim() || submitting) return
    setSubmitting(true)
    setFormError('')
    try {
      await onCreate(name.trim())
      setName('')
    } catch (err) {
      setFormError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  function startEdit(category) {
    setEditingId(category.id)
    setEditingName(category.name)
    setFormError('')
  }

  function cancelEdit() {
    setEditingId(null)
    setEditingName('')
  }

  async function handleDelete(category) {
    const confirmed = window.confirm(
      `Delete category "${category.name}"? Categories can only be deleted when they contain no products.`,
    )
    if (!confirmed || submitting) return

    setSubmitting(true)
    setFormError('')
    try {
      await onDelete(category.id)
      if (editingId === category.id) cancelEdit()
    } catch (err) {
      setFormError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  async function handleUpdate(e) {
    e.preventDefault()
    if (!editingName.trim() || submitting) return
    setSubmitting(true)
    setFormError('')
    try {
      await onUpdate(editingId, editingName.trim())
      cancelEdit()
    } catch (err) {
      setFormError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="manager-section">
      <h2>Categories</h2>
      {formError && <p className="error">{formError}</p>}

      <ul className="category-list">
        {categories.map((category) => (
          <li key={category.id}>
            {editingId === category.id ? (
              <form className="inline-form" onSubmit={handleUpdate}>
                <input
                  value={editingName}
                  onChange={(e) => setEditingName(e.target.value)}
                  disabled={submitting}
                />
                <button type="submit" className="secondary-btn" disabled={submitting}>
                  Save
                </button>
                <button type="button" className="secondary-btn" onClick={cancelEdit} disabled={submitting}>
                  Cancel
                </button>
              </form>
            ) : (
              <>
                <span>{category.name}</span>
                <div className="row-actions">
                  <button
                    type="button"
                    className="secondary-btn"
                    onClick={() => startEdit(category)}
                    disabled={submitting}
                  >
                    Edit
                  </button>
                  <button
                    type="button"
                    className="remove-btn"
                    onClick={() => handleDelete(category)}
                    disabled={submitting}
                  >
                    Delete
                  </button>
                </div>
              </>
            )}
          </li>
        ))}
      </ul>

      <form className="inline-form" onSubmit={handleCreate}>
        <input
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="New category name"
          disabled={submitting}
        />
        <button type="submit" className="place-order-btn" disabled={submitting}>
          {submitting ? 'Adding…' : 'Add Category'}
        </button>
      </form>
    </section>
  )
}

export default CategoryManager
