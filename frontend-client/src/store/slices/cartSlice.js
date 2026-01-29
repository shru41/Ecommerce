import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import api from '../../services/api'

export const fetchCart = createAsyncThunk(
  'cart/fetchCart',
  async (userId, { rejectWithValue }) => {
    try {
      const response = await api.get(`/api/cart/user/${userId}`)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch cart')
    }
  }
)

export const addToCart = createAsyncThunk(
  'cart/addToCart',
  async ({ userId, productId, quantity }, { rejectWithValue }) => {
    try {
      const response = await api.post(`/api/cart/user/${userId}/items`, {
        productId,
        quantity,
      })
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to add to cart')
    }
  }
)

export const removeFromCart = createAsyncThunk(
  'cart/removeFromCart',
  async ({ userId, itemId }, { rejectWithValue }) => {
    try {
      const response = await api.delete(`/api/cart/user/${userId}/items/${itemId}`)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to remove from cart')
    }
  }
)

export const updateCartItem = createAsyncThunk(
  'cart/updateCartItem',
  async ({ userId, itemId, quantity }, { rejectWithValue }) => {
    try {
      const response = await api.put(`/api/cart/user/${userId}/items/${itemId}?quantity=${quantity}`)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to update cart')
    }
  }
)

export const validateCart = createAsyncThunk(
  'cart/validateCart',
  async (userId, { rejectWithValue }) => {
    try {
      const response = await api.post(`/api/cart/user/${userId}/validate`)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Cart validation failed')
    }
  }
)

const cartSlice = createSlice({
  name: 'cart',
  initialState: {
    items: [],
    totalAmount: 0,
    loading: false,
    error: null,
    validation: null,
  },
  reducers: {
    clearCart: (state) => {
      state.items = []
      state.totalAmount = 0
    },
    clearValidation: (state) => {
      state.validation = null
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchCart.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchCart.fulfilled, (state, action) => {
        state.loading = false
        state.items = action.payload.items || []
        state.totalAmount = action.payload.totalAmount || 0
      })
      .addCase(fetchCart.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      .addCase(addToCart.fulfilled, (state, action) => {
        state.items = action.payload.items || []
        state.totalAmount = action.payload.totalAmount || 0
      })
      .addCase(removeFromCart.fulfilled, (state, action) => {
        state.items = action.payload.items || []
        state.totalAmount = action.payload.totalAmount || 0
      })
      .addCase(updateCartItem.fulfilled, (state, action) => {
        state.items = action.payload.items || []
        state.totalAmount = action.payload.totalAmount || 0
      })
      .addCase(validateCart.fulfilled, (state, action) => {
        state.validation = action.payload
      })
  },
})

export const { clearCart, clearValidation } = cartSlice.actions
export default cartSlice.reducer
