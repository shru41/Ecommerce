import React, { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { fetchProducts, fetchCategories, setSelectedCategory } from '../store/slices/productSlice'
import { addToCart } from '../store/slices/cartSlice'
import { toast } from 'react-toastify'
import ProductCard from '../components/products/ProductCard'
import Loading from '../components/common/Loading'
import './Products.css'

const Products = () => {
  const dispatch = useDispatch()
  const { items: products, categories, selectedCategory, loading } = useSelector(
    (state) => state.products
  )
  const { user } = useSelector((state) => state.auth)

  useEffect(() => {
    dispatch(fetchCategories())
    dispatch(fetchProducts({ categoryId: selectedCategory }))
  }, [dispatch, selectedCategory])

  const handleCategoryClick = (categoryId) => {
    dispatch(setSelectedCategory(categoryId))
    dispatch(fetchProducts({ categoryId }))
  }

  const handleAddToCart = async (productId, quantity) => {
    if (!user) {
      toast.error('Please login to add items to cart')
      return
    }
    const result = await dispatch(addToCart({ userId: user.id, productId, quantity }))
    if (addToCart.fulfilled.match(result)) {
      toast.success('Product added to cart!')
    } else {
      toast.error(result.payload || 'Failed to add to cart')
    }
  }

  return (
    <div className="container">
      <h1>Products</h1>
      
      <div className="category-filter">
        <button
          className={selectedCategory === null ? 'active' : ''}
          onClick={() => handleCategoryClick(null)}
        >
          All
        </button>
        {categories.map((category) => (
          <button
            key={category.id}
            className={selectedCategory === category.id ? 'active' : ''}
            onClick={() => handleCategoryClick(category.id)}
          >
            {category.name}
          </button>
        ))}
      </div>

      {loading ? (
        <Loading />
      ) : products.length === 0 ? (
        <div className="empty-state">
          <h3>No products found</h3>
          <p>Try selecting a different category</p>
        </div>
      ) : (
        <div className="products-grid">
          {products.map((product) => (
            <ProductCard
              key={product.id}
              product={product}
              onAddToCart={handleAddToCart}
            />
          ))}
        </div>
      )}
    </div>
  )
}

export default Products
