import axiosClient from "../AxiosClient";
import { API_ROUTE } from "../../utils/Constants";

const buildQuery = (params = {}) => {
  const searchParams = new URLSearchParams();

  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      searchParams.append(key, value);
    }
  });

  return searchParams.toString();
};

const membershipApi = {
  getUsers: async (params) => {
    try {
      return await axiosClient.get(
        `${API_ROUTE.GET_MEMBERSHIP_USERS}?${buildQuery(params)}`
      );
    } catch (error) {
      return { error };
    }
  },

  getSettings: async () => {
    try {
      return await axiosClient.get(API_ROUTE.GET_ADMIN_MEMBERSHIP_SETTINGS);
    } catch (error) {
      return { error };
    }
  },

  updateSettings: async (payload) => {
    try {
      return await axiosClient.patch(
        API_ROUTE.UPDATE_ADMIN_MEMBERSHIP_SETTINGS,
        payload
      );
    } catch (error) {
      return { error };
    }
  },

  getUserDetail: async (userId) => {
    try {
      return await axiosClient.get(
        `${API_ROUTE.GET_ADMIN_MEMBERSHIP_USER_DETAIL}${userId}`
      );
    } catch (error) {
      return { error };
    }
  },

  updateUserOverride: async ({ userId, vipOverrideMode }) => {
    try {
      return await axiosClient.patch(
        `${API_ROUTE.UPDATE_ADMIN_MEMBERSHIP_USER_OVERRIDE}${userId}/override`,
        { vipOverrideMode }
      );
    } catch (error) {
      return { error };
    }
  },
};

export default membershipApi;
