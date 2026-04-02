import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import passTicketApi from "../../services/passTickets/PassTicketApi";

const resolveErrorPayload = (error) => error?.data || error;

export const getPublicPassTicketListings = createAsyncThunk(
  "passTickets/getPublicPassTicketListings",
  async (params) => {
    try {
      const response = await passTicketApi.getPublicListings(params);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getPassTicketListingById = createAsyncThunk(
  "passTickets/getPassTicketListingById",
  async (listingId) => {
    try {
      const response = await passTicketApi.getListingById(listingId);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getMyPassTicketListings = createAsyncThunk(
  "passTickets/getMyPassTicketListings",
  async (params) => {
    try {
      const response = await passTicketApi.getMyListings(params);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getEligiblePassTicketBookings = createAsyncThunk(
  "passTickets/getEligiblePassTicketBookings",
  async (params) => {
    try {
      const response = await passTicketApi.getEligibleBookings(params);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const createPassTicketListing = createAsyncThunk(
  "passTickets/createPassTicketListing",
  async (data) => {
    try {
      const response = await passTicketApi.createListing(data);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const cancelPassTicketListing = createAsyncThunk(
  "passTickets/cancelPassTicketListing",
  async (listingId) => {
    try {
      const response = await passTicketApi.cancelListing(listingId);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const createPassTicketOrder = createAsyncThunk(
  "passTickets/createPassTicketOrder",
  async (data) => {
    try {
      const response = await passTicketApi.createOrder(data);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const confirmPassTicketOrder = createAsyncThunk(
  "passTickets/confirmPassTicketOrder",
  async ({ orderId, data }) => {
    try {
      const response = await passTicketApi.confirmOrder(orderId, data);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

const passTicketSlice = createSlice({
  name: "passTickets",
  initialState: {
    publicListings: [],
    myListings: [],
    eligibleBookings: [],
    selectedListing: null,
    selectedOrder: null,
    publicPage: 1,
    publicLimit: 10,
    publicTotals: 0,
    myPage: 1,
    myLimit: 10,
    myTotals: 0,
    eligiblePage: 1,
    eligibleLimit: 10,
    eligibleTotals: 0,
    isLoading: false,
    isSubmitting: false,
    message: "",
    error: null,
  },
  reducers: {
    clearPassTicketState: (state) => {
      state.message = "";
      state.error = null;
      state.selectedOrder = null;
    },
  },
  extraReducers: (builder) => {
    builder.addCase(getPublicPassTicketListings.pending, (state) => {
      state.isLoading = true;
    });

    builder.addCase(getPublicPassTicketListings.fulfilled, (state, action) => {
      state.isLoading = false;

      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Không thể tải danh sách vé";
        return;
      }

      state.error = null;
      state.publicListings = action.payload?.data || [];
      state.publicPage = action.payload?.page || 1;
      state.publicLimit = action.payload?.limit || 10;
      state.publicTotals = action.payload?.totals || 0;
    });

    builder.addCase(getPassTicketListingById.pending, (state) => {
      state.isLoading = true;
    });

    builder.addCase(getPassTicketListingById.fulfilled, (state, action) => {
      state.isLoading = false;

      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Không thể tải chi tiết vé";
        state.selectedListing = null;
        return;
      }

      state.error = null;
      state.selectedListing = action.payload;
    });

    builder.addCase(getMyPassTicketListings.pending, (state) => {
      state.isLoading = true;
    });

    builder.addCase(getMyPassTicketListings.fulfilled, (state, action) => {
      state.isLoading = false;

      if (action.payload?.error) {
        state.error =
          action.payload.error?.message || "Không thể tải danh sách vé của bạn";
        return;
      }

      state.error = null;
      state.myListings = action.payload?.data || [];
      state.myPage = action.payload?.page || 1;
      state.myLimit = action.payload?.limit || 10;
      state.myTotals = action.payload?.totals || 0;
    });

    builder.addCase(getEligiblePassTicketBookings.pending, (state) => {
      state.isLoading = true;
    });

    builder.addCase(
      getEligiblePassTicketBookings.fulfilled,
      (state, action) => {
        state.isLoading = false;

        if (action.payload?.error) {
          state.error =
            action.payload.error?.message || "Không thể tải danh sách booking đủ điều kiện";
          return;
        }

        state.error = null;
        state.eligibleBookings = action.payload?.data || [];
        state.eligiblePage = action.payload?.page || 1;
        state.eligibleLimit = action.payload?.limit || 10;
        state.eligibleTotals = action.payload?.totals || 0;
      }
    );

    builder.addCase(createPassTicketListing.pending, (state) => {
      state.isSubmitting = true;
    });

    builder.addCase(createPassTicketListing.fulfilled, (state, action) => {
      state.isSubmitting = false;

      if (action.payload?.error) {
        state.message = "";
        state.error =
          action.payload.error?.message || "Không thể tạo listing pass vé";
        return;
      }

      state.error = null;
      state.message = action.payload?.message || "Tạo listing thành công";
    });

    builder.addCase(cancelPassTicketListing.pending, (state) => {
      state.isSubmitting = true;
    });

    builder.addCase(cancelPassTicketListing.fulfilled, (state, action) => {
      state.isSubmitting = false;

      if (action.payload?.error) {
        state.error =
          action.payload.error?.message || "Không thể hủy listing pass vé";
        return;
      }

      state.error = null;
      state.message = action.payload?.message || "Hủy listing thành công";
    });

    builder.addCase(createPassTicketOrder.pending, (state) => {
      state.isSubmitting = true;
    });

    builder.addCase(createPassTicketOrder.fulfilled, (state, action) => {
      state.isSubmitting = false;

      if (action.payload?.error) {
        state.error =
          action.payload.error?.message || "Không thể tạo đơn hàng pass vé";
        return;
      }

      state.error = null;
      state.message = action.payload?.message || "Tạo đơn hàng thành công";
      state.selectedOrder = action.payload?.data || null;
    });

    builder.addCase(confirmPassTicketOrder.pending, (state) => {
      state.isSubmitting = true;
    });

    builder.addCase(confirmPassTicketOrder.fulfilled, (state, action) => {
      state.isSubmitting = false;

      if (action.payload?.error) {
        state.error =
          action.payload.error?.message || "Không thể xác nhận đơn hàng pass vé";
        return;
      }

      state.error = null;
      state.message = action.payload?.message || "Xác nhận đơn hàng thành công";
      state.selectedOrder = action.payload?.data || null;
    });
  },
});

export const { clearPassTicketState } = passTicketSlice.actions;

const { reducer } = passTicketSlice;

export default reducer;
