import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import membershipApi from "../../services/membership/MembershipApi";

const resolveErrorPayload = (error) => error?.data || error;

export const getMembershipUsers = createAsyncThunk(
  "membership/getMembershipUsers",
  async (params) => {
    try {
      const response = await membershipApi.getUsers(params);
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getAdminMembershipSettings = createAsyncThunk(
  "membership/getAdminMembershipSettings",
  async () => {
    try {
      const response = await membershipApi.getSettings();
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const updateAdminMembershipSettings = createAsyncThunk(
  "membership/updateAdminMembershipSettings",
  async (payload) => {
    try {
      const response = await membershipApi.updateSettings(payload);
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const getAdminMembershipUserDetail = createAsyncThunk(
  "membership/getAdminMembershipUserDetail",
  async (userId) => {
    try {
      const response = await membershipApi.getUserDetail(userId);
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response.data;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

export const updateAdminMembershipUserOverride = createAsyncThunk(
  "membership/updateAdminMembershipUserOverride",
  async (payload) => {
    try {
      const response = await membershipApi.updateUserOverride(payload);
      if (response?.error) {
        return { error: resolveErrorPayload(response.error) };
      }
      return response;
    } catch (error) {
      return { error: resolveErrorPayload(error) };
    }
  }
);

const membershipSlice = createSlice({
  name: "membership",
  initialState: {
    users: [],
    page: 1,
    limit: 10,
    totals: 0,
    settings: null,
    selectedUserMembership: null,
    isLoading: false,
    isSubmitting: false,
    message: "",
    error: null,
  },
  reducers: {
    clearMembershipAdminState: (state) => {
      state.message = "";
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder.addCase(getMembershipUsers.pending, (state) => {
      state.isLoading = true;
    });
    builder.addCase(getMembershipUsers.fulfilled, (state, action) => {
      state.isLoading = false;
      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Cannot load users";
        return;
      }
      state.error = null;
      state.users = action.payload?.data || [];
      state.page = action.payload?.page || 1;
      state.limit = action.payload?.limit || 10;
      state.totals = action.payload?.totals || 0;
    });

    builder.addCase(getAdminMembershipSettings.fulfilled, (state, action) => {
      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Cannot load settings";
        return;
      }
      state.settings = action.payload;
    });

    builder.addCase(getAdminMembershipUserDetail.fulfilled, (state, action) => {
      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Cannot load detail";
        return;
      }
      state.selectedUserMembership = action.payload;
    });

    builder.addCase(updateAdminMembershipSettings.pending, (state) => {
      state.isSubmitting = true;
    });
    builder.addCase(updateAdminMembershipSettings.fulfilled, (state, action) => {
      state.isSubmitting = false;
      if (action.payload?.error) {
        state.error = action.payload.error?.message || "Cannot update settings";
        return;
      }
      state.message = action.payload?.message || "Membership settings updated";
    });

    builder.addCase(updateAdminMembershipUserOverride.pending, (state) => {
      state.isSubmitting = true;
    });
    builder.addCase(
      updateAdminMembershipUserOverride.fulfilled,
      (state, action) => {
        state.isSubmitting = false;
        if (action.payload?.error) {
          state.error =
            action.payload.error?.message || "Cannot update override";
          return;
        }
        state.message = action.payload?.message || "User override updated";
      }
    );
  },
});

export const { clearMembershipAdminState } = membershipSlice.actions;

const { reducer } = membershipSlice;

export default reducer;
