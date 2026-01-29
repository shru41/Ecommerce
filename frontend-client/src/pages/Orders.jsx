import React, { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { Link } from 'react-router-dom'
import { fetchOrders } from '../store/slices/orderSlice'
import Loading from '../components/common/Loading'
import './Orders.css'

const Orders = () => {
  const dispatch = useDispatch()
  const { user } = useSelector((state) => state.auth)
  const { orders, loading } = useSelector((state) => state.orders)

  useEffect(() => {
    if (user) {
      dispatch(fetchOrders(user.id))
    }
  }, [dispatch, user])

  if (loading) {
    return <Loading />
  }

  return (
    <div className="container">
      <h1>My Orders</h1>
      {orders.length === 0 ? (
        <div className="empty-state">
          <h3>You have no orders yet</h3>
          <Link to="/products" className="btn btn-primary">
            Start Shopping
          </Link>
        </div>
      ) : (
        <div className="orders-list">
          {orders.map((order) => (
            <div key={order.id} className="order-card">
              <div className="order-header">
                <div>
                  <h3>Order #{order.id}</h3>
                  <p className="order-date">
                    {new Date(order.createdAt).toLocaleDateString()} at{' '}
                    {new Date(order.createdAt).toLocaleTimeString()}
                  </p>
                </div>
                <span className={`order-status status-${order.status.toLowerCase()}`}>
                  {order.status}
                </span>
              </div>
              <div className="order-details">
                <p>
                  <strong>Total:</strong> ${parseFloat(order.totalAmount).toFixed(2)}
                </p>
                <p>
                  <strong>Payment:</strong> {order.paymentMethod} - {order.paymentStatus}
                </p>
                <p>
                  <strong>Items:</strong> {order.items?.length || 0}
                </p>
              </div>
              <Link to={`/orders/${order.id}`} className="btn btn-primary">
                View Details
              </Link>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

export default Orders
