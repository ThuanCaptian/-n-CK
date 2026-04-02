import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import passTicketApi from "../../services/passTickets/PassTicketApi";

const resolveErrorPayload = (error) => error?.data || error;

export const getAdminPassTicketListings = createAsyncThunk(
  "passTickets/getAdminPassTicketListings",
  async (params) => {
    try {
      const response = await passTicketApi.getListings(params);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getAdminPassTicketListingById = createAsyncThunk(
  "passTickets/getAdminPassTicketListingById",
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

export const updateAdminPassTicketListingStatus = createAsyncThunk(
  "passTickets/updateAdminPassTicketListingStatus",
  async (payload) => {
    try {
      const response = await passTicketApi.updateListingStatus(payload);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getAdminPassTicketOrders = createAsyncThunk(
  "passTickets/getAdminPassTicketOrders",
  async (params) => {
    try {
      const response = await passTicketApi.getOrders(params);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const updateAdminPassTicketOrderStatus = createAsyncThunk(
  "passTickets/updateAdminPassTicketOrderStatus",
  async (payload) => {
    try {
      const response = await passTicketApi.updateOrderStatus(payload);

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getAdminPassTicketStatistics = createAsyncThunk(
  "passTickets/getAdminPassTicketStatistics",
  async () => {
    try {
      const response = await passTicketApi.getStatistics();

      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }

      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

const passTicketSlice = createSlice({
  name: "passTickets",
  initialState: {
    listings: [],
    selectedListing: null,
    orders: [],
    statistics: null,
    listingPage: 1,
    listingLimit: 10,
    listingTotals: 0,
    orderPage: 1,
    orderLimit: 10,
    orderTotals: 0,
    isLoading: false,
    isSubmitting: false,
    message: "",
    error: null,
  },
  reducers: {
    clearPassTicketAdminState: (state) => {
      state.message = "";
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder.addCase(getAdminPassTicketListings.pending, (state) => {
      state.isLoading = true;
    });

    builder.addCase(getAdminPassTicketListings.fulfilled, (state, action) => {
      state.isLoading = false;

      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Cannot load listings";
        return;
      }

      state.error = null;
      state.listings = action.payload?.data || [];
      state.listingPage = action.payload?.page || 1;
      state.listingLimit = action.payload?.limit || 10;
      state.listingTotals = action.payload?.totals || 0;
    });

    builder.addCase(
      getAdminPassTicketListingById.fulfilled,
      (state, action) => {
        if (action.payload?.error) {
          state.error = action.payload.error?.message || "Cannot load detail";
          return;
        }

        state.selectedListing = action.payload;
      }
    );

    builder.addCase(updateAdminPassTicketListingStatus.pending, (state) => {
      state.isSubmitting = true;
    });

    builder.addCase(
      updateAdminPassTicketListingStatus.fulfilled,
      (state, action) => {
        state.isSubmitting = false;

        if (action.payload?.error) {
          state.error = action.payload.error?.message || "Cannot update listing";
          return;
        }

        state.message = action.payload?.message || "Listing updated";
        state.error = null;
      }
    );

    builder.addCase(getAdminPassTicketOrders.pending, (state) => {
      state.isLoading = true;
    });

    builder.addCase(getAdminPassTicketOrders.fulfilled, (state, action) => {
      state.isLoading = false;

      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Cannot load orders";
        return;
      }

      state.error = null;
      state.orders = action.payload?.data || [];
      state.orderPage = action.payload?.page || 1;
      state.orderLimit = action.payload?.limit || 10;
      state.orderTotals = action.payload?.totals || 0;
    });

    builder.addCase(updateAdminPassTicketOrderStatus.pending, (state) => {
      state.isSubmitting = true;
    });

    builder.addCase(
      updateAdminPassTicketOrderStatus.fulfilled,
      (state, action) => {
        state.isSubmitting = false;

        if (action.payload?.error) {
          state.error = action.payload.error?.message || "Cannot update order";
          return;
        }

        state.message = action.payload?.message || "Order updated";
        state.error = null;
      }
    );

    builder.addCase(
      getAdminPassTicketStatistics.fulfilled,
      (state, action) => {
        if (action.payload?.error) {
          state.error =
            action.payload.error?.message || "Cannot load statistics";
          return;
        }

        state.statistics = action.payload;
      }
    );
  },
});

export const { clearPassTicketAdminState } = passTicketSlice.actions;

const { reducer } = passTicketSlice;

export default reducer;
