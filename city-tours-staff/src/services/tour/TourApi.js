import axiosClient from "../AxiosClient";
import { API_ROUTE } from "../../utils/Constants";

const tourApi = {
  getTourById: async (tourId) => {
    const url = `${API_ROUTE.GET_TOUR_BY_ID}${tourId}`;

    try {
      const response = await axiosClient.get(url);
      return response;
    } catch (error) {
      return { error };
    }
  },

  uploadTourPanorama360: async (file) => {
    const formData = new FormData();
    formData.append("panorama360", file);

    try {
      const response = await axiosClient.post(
        API_ROUTE.UPLOAD_TOUR_PANORAMA_360,
        formData
      );
      return response;
    } catch (error) {
      return { error };
    }
  },

  updateTourPanorama360: async (tourId, panorama360Url) => {
    const url = `${API_ROUTE.TOUR_PANORAMA_360}${tourId}/panorama-360`;

    try {
      const response = await axiosClient.patch(url, { panorama360Url });
      return response;
    } catch (error) {
      return { error };
    }
  },

  removeTourPanorama360: async (tourId) => {
    const url = `${API_ROUTE.TOUR_PANORAMA_360}${tourId}/panorama-360`;

    try {
      const response = await axiosClient.delete(url);
      return response;
    } catch (error) {
      return { error };
    }
  },
};

export default tourApi;
