import React, { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { fetchCart, removeFromCart, updateCartItem } from '../store/slices/cartSlice'
import { toast } from 'react-toastify'
import Loading from '../components/common/Loading'
import './Cart.css'

const Cart = () => {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const { user } = useSelector((state) => state.auth)
  const { items, totalAmount, loading } = useSelector((state) => state.cart)

  useEffect(() => {
    if (user) {
      dispatch(fetchCart(user.id))
    }
  }, [dispatch, user])

  const handleRemove = async (itemId) => {
    const result = await dispatch(removeFromCart({ userId: user.id, itemId }))
    if (removeFromCart.fulfilled.match(result)) {
      toast.success('Item removed from cart')
    }
  }

  const handleQuantityChange = async (itemId, newQuantity) => {
    if (newQuantity < 1) {
      handleRemove(itemId)
      return
    }
    await dispatch(updateCartItem({ userId: user.id, itemId, quantity: newQuantity }))
  }

  if (loading) {
    return <Loading />
  }

  return (
    <div className="container">
      <h1>Shopping Cart</h1>
      {items.length === 0 ? (
        <div className="empty-state">
          <h3>Your cart is empty</h3>
          <button onClick={() => navigate('/products')} className="btn btn-primary">
            Continue Shopping
          </button>
        </div>
      ) : (
        <>
          <div className="cart-table-container">
            <table className="cart-table">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Price</th>
                  <th>Quantity</th>
                  <th>Subtotal</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {items.map((item) => (
                  <tr key={item.id}>
                    <td>{item.productName || `Product #${item.productId}`}</td>
                    <td>${parseFloat(item.price).toFixed(2)}</td>
                    <td>
                      <input
                        type="number"
                        min="1"
                        value={item.quantity}
                        onChange={(e) =>
                          handleQuantityChange(item.id, parseInt(e.target.value) || 1)
                        }
                        className="quantity-input"
                      />
                    </td>
                    <td>
                      ${(parseFloat(item.price) * item.quantity).toFixed(2)}
                    </td>
                    <td>
                      <button
                        onClick={() => handleRemove(item.id)}
                        className="btn btn-danger"
                      >
                        Remove
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
              <tfoot>
                <tr>
                  <td colSpan="3">
                    <strong>Total</strong>
                  </td>
                  <td colSpan="2">
                    <strong>${parseFloat(totalAmount).toFixed(2)}</strong>
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>
          <div className="cart-actions">
            <button onClick={() => navigate('/products')} className="btn btn-secondary">
              Continue Shopping
            </button>
            <button onClick={() => navigate('/checkout')} className="btn btn-primary btn-large">
              Proceed to Checkout
            </button>
          </div>
        </>
      )}
    </div>
  )
}

export default Cart
