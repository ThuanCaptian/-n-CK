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

const passTicketApi = {
  getListings: async (params) => {
    try {
      return await axiosClient.get(
        `${API_ROUTE.GET_ADMIN_PASS_TICKET_LISTINGS}?${buildQuery(params)}`
      );
    } catch (error) {
      return { error };
    }
  },

  getListingById: async (listingId) => {
    try {
      return await axiosClient.get(
        `${API_ROUTE.GET_ADMIN_PASS_TICKET_LISTING_BY_ID}${listingId}`
      );
    } catch (error) {
      return { error };
    }
  },

  updateListingStatus: async ({ listingId, status }) => {
    try {
      return await axiosClient.patch(
        `${API_ROUTE.UPDATE_ADMIN_PASS_TICKET_LISTING_STATUS}${listingId}/status`,
        { status }
      );
    } catch (error) {
      return { error };
    }
  },

  getOrders: async (params) => {
    try {
      return await axiosClient.get(
        `${API_ROUTE.GET_ADMIN_PASS_TICKET_ORDERS}?${buildQuery(params)}`
      );
    } catch (error) {
      return { error };
    }
  },

  updateOrderStatus: async ({ orderId, status }) => {
    try {
      return await axiosClient.patch(
        `${API_ROUTE.UPDATE_ADMIN_PASS_TICKET_ORDER_STATUS}${orderId}/status`,
        { status }
      );
    } catch (error) {
      return { error };
    }
  },

  getStatistics: async () => {
    try {
      return await axiosClient.get(API_ROUTE.GET_ADMIN_PASS_TICKET_STATISTICS);
    } catch (error) {
      return { error };
    }
  },
};

export default passTicketApi;
