import axiosClient from "../AxiosClient";
import { API_ROUTE } from "../../utils/Constants";

const membershipApi = {
  getMembershipStatus: async () => {
    try {
      return await axiosClient.get(API_ROUTE.MEMBERSHIP_STATUS);
    } catch (error) {
      return { error };
    }
  },

  getMembershipSettings: async () => {
    try {
      return await axiosClient.get(API_ROUTE.MEMBERSHIP_SETTINGS);
    } catch (error) {
      return { error };
    }
  },

  quoteTourBooking: async (data) => {
    try {
      return await axiosClient.post(API_ROUTE.TOUR_BOOKING_QUOTE, data);
    } catch (error) {
      return { error };
    }
  },

  createTourBookingWithPaymentOption: async (data) => {
    try {
      return await axiosClient.post(
        API_ROUTE.CREATE_TOUR_BOOKING_WITH_PAYMENT_OPTION,
        data
      );
    } catch (error) {
      return { error };
    }
  },
};

export default membershipApi;
