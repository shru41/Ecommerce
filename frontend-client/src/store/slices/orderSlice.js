import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import api from '../../services/api'

export const fetchOrders = createAsyncThunk(
  'orders/fetchOrders',
  async (userId, { rejectWithValue }) => {
    try {
      const response = await api.get(`/api/orders/user/${userId}`)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch orders')
    }
  }
)

export const fetchOrderById = createAsyncThunk(
  'orders/fetchOrderById',
  async (orderId, { rejectWithValue }) => {
    try {
      const response = await api.get(`/api/orders/${orderId}`)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch order')
    }
  }
)

export const createOrder = createAsyncThunk(
  'orders/createOrder',
  async ({ userId, addressId, paymentMethod }, { rejectWithValue }) => {
    try {
      const response = await api.post('/api/orders', {
        userId,
        addressId,
        paymentMethod,
      })
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create order')
    }
  }
)

export const fetchAddresses = createAsyncThunk(
  'orders/fetchAddresses',
  async (userId, { rejectWithValue }) => {
    try {
      const response = await api.get(`/api/users/${userId}/addresses`)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch addresses')
    }
  }
)

export const addAddress = createAsyncThunk(
  'orders/addAddress',
  async ({ userId, address }, { rejectWithValue }) => {
    try {
      const response = await api.post(`/api/users/${userId}/addresses`, address)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to add address')
    }
  }
)

const orderSlice = createSlice({
  name: 'orders',
  initialState: {
    orders: [],
    selectedOrder: null,
    addresses: [],
    loading: false,
    error: null,
  },
  reducers: {
    clearSelectedOrder: (state) => {
      state.selectedOrder = null
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchOrders.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchOrders.fulfilled, (state, action) => {
        state.loading = false
        state.orders = action.payload
      })
      .addCase(fetchOrders.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      .addCase(fetchOrderById.fulfilled, (state, action) => {
        state.selectedOrder = action.payload
      })
      .addCase(createOrder.fulfilled, (state, action) => {
        state.orders.unshift(action.payload)
      })
      .addCase(fetchAddresses.fulfilled, (state, action) => {
        state.addresses = action.payload
      })
      .addCase(addAddress.fulfilled, (state, action) => {
        state.addresses.push(action.payload)
      })
  },
})

export const { clearSelectedOrder } = orderSlice.actions
export default orderSlice.reducer
