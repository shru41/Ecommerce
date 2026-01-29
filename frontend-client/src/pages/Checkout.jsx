import React, { useEffect, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { fetchCart, validateCart } from '../store/slices/cartSlice'
import { fetchAddresses, addAddress, createOrder } from '../store/slices/orderSlice'
import { clearCart } from '../store/slices/cartSlice'
import { toast } from 'react-toastify'
import Loading from '../components/common/Loading'
import './Checkout.css'

const Checkout = () => {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const { user } = useSelector((state) => state.auth)
  const { items, totalAmount, validation } = useSelector((state) => state.cart)
  const { addresses, loading } = useSelector((state) => state.orders)
  const [selectedAddress, setSelectedAddress] = useState('')
  const [paymentMethod, setPaymentMethod] = useState('CREDIT_CARD')
  const [showAddressForm, setShowAddressForm] = useState(false)
  const [newAddress, setNewAddress] = useState({
    street: '',
    city: '',
    state: '',
    zipCode: '',
    country: '',
    addressType: 'HOME',
    isDefault: false,
  })

  useEffect(() => {
    if (user) {
      dispatch(fetchCart(user.id))
      dispatch(fetchAddresses(user.id))
    }
  }, [dispatch, user])

  useEffect(() => {
    if (addresses.length > 0 && !selectedAddress) {
      const defaultAddr = addresses.find((a) => a.isDefault) || addresses[0]
      setSelectedAddress(defaultAddr.id.toString())
    }
  }, [addresses, selectedAddress])

  const handleValidateCart = async () => {
    const result = await dispatch(validateCart(user.id))
    if (validateCart.fulfilled.match(result)) {
      if (!result.payload.available) {
        toast.error('Some items are out of stock. Please update your cart.')
        navigate('/cart')
      }
    }
  }

  const handleAddAddress = async (e) => {
    e.preventDefault()
    const result = await dispatch(addAddress({ userId: user.id, address: newAddress }))
    if (addAddress.fulfilled.match(result)) {
      toast.success('Address added successfully')
      setShowAddressForm(false)
      setNewAddress({
        street: '',
        city: '',
        state: '',
        zipCode: '',
        country: '',
        addressType: 'HOME',
        isDefault: false,
      })
      dispatch(fetchAddresses(user.id))
    }
  }

  const handlePlaceOrder = async () => {
    if (!selectedAddress) {
      toast.error('Please select a shipping address')
      return
    }

    await handleValidateCart()

    const result = await dispatch(
      createOrder({
        userId: user.id,
        addressId: parseInt(selectedAddress),
        paymentMethod,
      })
    )

    if (createOrder.fulfilled.match(result)) {
      toast.success(`Order placed successfully! Order ID: ${result.payload.id}`)
      dispatch(clearCart())
      navigate('/orders')
    } else {
      toast.error(result.payload || 'Failed to place order')
    }
  }

  if (loading) {
    return <Loading />
  }

  return (
    <div className="container">
      <h1>Checkout</h1>
      <div className="checkout-container">
        <div className="checkout-section">
          <h2>Order Summary</h2>
          <div className="order-summary">
            {items.map((item) => (
              <div key={item.id} className="order-item">
                <span>{item.productName || `Product #${item.productId}`}</span>
                <span>Qty: {item.quantity}</span>
                <span>${(parseFloat(item.price) * item.quantity).toFixed(2)}</span>
              </div>
            ))}
            <div className="order-total">
              <strong>Total: ${parseFloat(totalAmount).toFixed(2)}</strong>
            </div>
          </div>
        </div>

        <div className="checkout-section">
          <h2>Shipping Address</h2>
          {addresses.length === 0 && !showAddressForm ? (
            <div>
              <p>No addresses found. Please add an address.</p>
              <button
                onClick={() => setShowAddressForm(true)}
                className="btn btn-primary"
              >
                Add Address
              </button>
            </div>
          ) : showAddressForm ? (
            <form onSubmit={handleAddAddress} className="address-form">
              <div className="form-group">
                <label>Street</label>
                <input
                  type="text"
                  value={newAddress.street}
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, street: e.target.value })
                  }
                  required
                />
              </div>
              <div className="form-group">
                <label>City</label>
                <input
                  type="text"
                  value={newAddress.city}
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, city: e.target.value })
                  }
                  required
                />
              </div>
              <div className="form-group">
                <label>State</label>
                <input
                  type="text"
                  value={newAddress.state}
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, state: e.target.value })
                  }
                  required
                />
              </div>
              <div className="form-group">
                <label>Zip Code</label>
                <input
                  type="text"
                  value={newAddress.zipCode}
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, zipCode: e.target.value })
                  }
                  required
                />
              </div>
              <div className="form-group">
                <label>Country</label>
                <input
                  type="text"
                  value={newAddress.country}
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, country: e.target.value })
                  }
                  required
                />
              </div>
              <div className="form-group">
                <label>Address Type</label>
                <select
                  value={newAddress.addressType}
                  onChange={(e) =>
                    setNewAddress({ ...newAddress, addressType: e.target.value })
                  }
                >
                  <option value="HOME">Home</option>
                  <option value="WORK">Work</option>
                  <option value="OTHER">Other</option>
                </select>
              </div>
              <div className="form-group">
                <label>
                  <input
                    type="checkbox"
                    checked={newAddress.isDefault}
                    onChange={(e) =>
                      setNewAddress({ ...newAddress, isDefault: e.target.checked })
                    }
                  />
                  Set as default address
                </label>
              </div>
              <div className="form-actions">
                <button type="submit" className="btn btn-primary">
                  Save Address
                </button>
                <button
                  type="button"
                  onClick={() => setShowAddressForm(false)}
                  className="btn btn-secondary"
                >
                  Cancel
                </button>
              </div>
            </form>
          ) : (
            <>
              <select
                value={selectedAddress}
                onChange={(e) => setSelectedAddress(e.target.value)}
                className="address-select"
              >
                {addresses.map((addr) => (
                  <option key={addr.id} value={addr.id}>
                    {addr.street}, {addr.city}, {addr.state} {addr.zipCode}
                    {addr.isDefault && ' (Default)'}
                  </option>
                ))}
              </select>
              <button
                onClick={() => setShowAddressForm(true)}
                className="btn btn-secondary"
                style={{ marginTop: '1rem' }}
              >
                Add New Address
              </button>
            </>
          )}

          <h2 style={{ marginTop: '2rem' }}>Payment Method</h2>
          <select
            value={paymentMethod}
            onChange={(e) => setPaymentMethod(e.target.value)}
            className="payment-select"
          >
            <option value="CREDIT_CARD">Credit Card</option>
            <option value="DEBIT_CARD">Debit Card</option>
            <option value="PAYPAL">PayPal</option>
          </select>

          <button
            onClick={handlePlaceOrder}
            className="btn btn-primary btn-large"
            style={{ marginTop: '2rem', width: '100%' }}
            disabled={!selectedAddress || items.length === 0}
          >
            Place Order
          </button>
        </div>
      </div>
    </div>
  )
}

export default Checkout
