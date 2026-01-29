import React, { useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { useDispatch, useSelector } from 'react-redux'
import { fetchOrderById } from '../store/slices/orderSlice'
import Loading from '../components/common/Loading'
import './OrderDetails.css'

const OrderDetails = () => {
  const { id } = useParams()
  const dispatch = useDispatch()
  const { selectedOrder, loading } = useSelector((state) => state.orders)

  useEffect(() => {
    dispatch(fetchOrderById(id))
  }, [dispatch, id])

  if (loading) {
    return <Loading />
  }

  if (!selectedOrder) {
    return (
      <div className="container">
        <div className="empty-state">
          <h3>Order not found</h3>
        </div>
      </div>
    )
  }

  return (
    <div className="container">
      <h1>Order Details #{selectedOrder.id}</h1>
      <div className="order-details-container">
        <div className="order-info-card">
          <h2>Order Information</h2>
          <div className="info-row">
            <span>Status:</span>
            <span className={`order-status status-${selectedOrder.status.toLowerCase()}`}>
              {selectedOrder.status}
            </span>
          </div>
          <div className="info-row">
            <span>Order Date:</span>
            <span>
              {new Date(selectedOrder.createdAt).toLocaleString()}
            </span>
          </div>
          <div className="info-row">
            <span>Payment Method:</span>
            <span>{selectedOrder.paymentMethod}</span>
          </div>
          <div className="info-row">
            <span>Payment Status:</span>
            <span>{selectedOrder.paymentStatus}</span>
          </div>
          <div className="info-row">
            <span>Total Amount:</span>
            <span className="total-amount">
              ${parseFloat(selectedOrder.totalAmount).toFixed(2)}
            </span>
          </div>
        </div>

        <div className="order-items-card">
          <h2>Order Items</h2>
          <table className="order-items-table">
            <thead>
              <tr>
                <th>Product</th>
                <th>Quantity</th>
                <th>Price</th>
                <th>Subtotal</th>
              </tr>
            </thead>
            <tbody>
              {selectedOrder.items?.map((item) => (
                <tr key={item.id}>
                  <td>{item.productName}</td>
                  <td>{item.quantity}</td>
                  <td>${parseFloat(item.price).toFixed(2)}</td>
                  <td>${parseFloat(item.subtotal).toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <td colSpan="3">
                  <strong>Total</strong>
                </td>
                <td>
                  <strong>${parseFloat(selectedOrder.totalAmount).toFixed(2)}</strong>
                </td>
              </tr>
            </tfoot>
          </table>
        </div>
      </div>
    </div>
  )
}

export default OrderDetails
