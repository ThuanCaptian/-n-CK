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
  getPublicListings: async (params) => {
    const url = `${API_ROUTE.GET_PUBLIC_PASS_TICKET_LISTINGS}?${buildQuery(
      params
    )}`;

    try {
      return await axiosClient.get(url);
    } catch (error) {
      return { error };
    }
  },

  getListingById: async (listingId) => {
    const url = `${API_ROUTE.GET_PASS_TICKET_LISTING_BY_ID}${listingId}`;

    try {
      return await axiosClient.get(url);
    } catch (error) {
      return { error };
    }
  },

  getMyListings: async (params) => {
    const url = `${API_ROUTE.GET_MY_PASS_TICKET_LISTINGS}?${buildQuery(
      params
    )}`;

    try {
      return await axiosClient.get(url);
    } catch (error) {
      return { error };
    }
  },

  getEligibleBookings: async (params) => {
    const url = `${API_ROUTE.GET_PASS_TICKET_ELIGIBLE_BOOKINGS}?${buildQuery(
      params
    )}`;

    try {
      return await axiosClient.get(url);
    } catch (error) {
      return { error };
    }
  },

  createListing: async (data) => {
    try {
      return await axiosClient.post(API_ROUTE.CREATE_PASS_TICKET_LISTING, data);
    } catch (error) {
      return { error };
    }
  },

  cancelListing: async (listingId) => {
    try {
      return await axiosClient.patch(
        `${API_ROUTE.CANCEL_PASS_TICKET_LISTING}${listingId}/cancel`
      );
    } catch (error) {
      return { error };
    }
  },

  createOrder: async (data) => {
    try {
      return await axiosClient.post(API_ROUTE.CREATE_PASS_TICKET_ORDER, data);
    } catch (error) {
      return { error };
    }
  },

  confirmOrder: async (orderId, data) => {
    try {
      return await axiosClient.post(
        `${API_ROUTE.CONFIRM_PASS_TICKET_ORDER}${orderId}/confirm`,
        data
      );
    } catch (error) {
      return { error };
    }
  },
};

export default passTicketApi;
