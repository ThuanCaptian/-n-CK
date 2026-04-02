import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import membershipApi from "../../services/membership/MembershipApi";

const resolveErrorPayload = (error) => error?.data || error;

export const getMembershipStatus = createAsyncThunk(
  "membership/getMembershipStatus",
  async () => {
    try {
      const response = await membershipApi.getMembershipStatus();
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getMembershipSettings = createAsyncThunk(
  "membership/getMembershipSettings",
  async () => {
    try {
      const response = await membershipApi.getMembershipSettings();
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const quoteTourBooking = createAsyncThunk(
  "membership/quoteTourBooking",
  async (payload) => {
    try {
      const response = await membershipApi.quoteTourBooking(payload);
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const createTourBookingWithPaymentOption = createAsyncThunk(
  "membership/createTourBookingWithPaymentOption",
  async (payload) => {
    try {
      const response = await membershipApi.createTourBookingWithPaymentOption(
        payload
      );
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

const membershipSlice = createSlice({
  name: "membership",
  initialState: {
    statusInfo: null,
    settings: null,
    bookingQuote: null,
    createdBooking: null,
    isLoading: false,
    isSubmitting: false,
    message: "",
    error: null,
  },
  reducers: {
    clearMembershipState: (state) => {
      state.message = "";
      state.error = null;
    },
    clearBookingQuote: (state) => {
      state.bookingQuote = null;
      state.createdBooking = null;
    },
  },
  extraReducers: (builder) => {
    builder.addCase(getMembershipStatus.pending, (state) => {
      state.isLoading = true;
    });
    builder.addCase(getMembershipStatus.fulfilled, (state, action) => {
      state.isLoading = false;
      if (action.payload?.error) {
        state.error =
          action.payload.error?.message || "Không thể tải hạng thành viên";
        return;
      }
      state.error = null;
      state.statusInfo = action.payload;
    });
    builder.addCase(getMembershipStatus.rejected, (state, action) => {
      state.isLoading = false;
      state.error = action.error.message;
    });

    builder.addCase(getMembershipSettings.fulfilled, (state, action) => {
      if (action.payload?.error) {
        state.error =
          action.payload.error?.message || "Không thể tải cấu hình";
        return;
      }
      state.settings = action.payload;
    });

    builder.addCase(quoteTourBooking.pending, (state) => {
      state.isLoading = true;
    });
    builder.addCase(quoteTourBooking.fulfilled, (state, action) => {
      state.isLoading = false;
      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Không thể báo giá";
        state.bookingQuote = null;
        return;
      }
      state.error = null;
      state.bookingQuote = action.payload;
    });
    builder.addCase(quoteTourBooking.rejected, (state, action) => {
      state.isLoading = false;
      state.error = action.error.message;
      state.bookingQuote = null;
    });

    builder.addCase(createTourBookingWithPaymentOption.pending, (state) => {
      state.isSubmitting = true;
    });
    builder.addCase(
      createTourBookingWithPaymentOption.fulfilled,
      (state, action) => {
        state.isSubmitting = false;
        if (action.payload?.error) {
          state.error =
            action.payload.error?.message || "Không thể tạo booking";
          return;
        }
        state.error = null;
        state.createdBooking = action.payload;
        state.message = "Tạo booking thành công";
      }
    );
    builder.addCase(
      createTourBookingWithPaymentOption.rejected,
      (state, action) => {
        state.isSubmitting = false;
        state.error = action.error.message;
      }
    );
  },
});

export const { clearMembershipState, clearBookingQuote } =
  membershipSlice.actions;

const { reducer } = membershipSlice;

export default reducer;
