import axiosClient from "../AxiosClient";
import { API_ROUTE } from "../../utils/Constants";

const paymentApi = {
  createPaymentOrder: async ({ amount, orderInfo }) => {
    try {
      return await axiosClient.post(
        `${API_ROUTE.CREATE_PAYMENT_ORDER}?amount=${Math.round(
          amount
        )}&orderInfo=${encodeURIComponent(orderInfo)}`
      );
    } catch (error) {
      return { error };
    }
  },
};

export default paymentApi;
