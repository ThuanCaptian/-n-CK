export const BASE_URL = "http://localhost:5050/api/";

export const API_ROUTE = {
  // Auth
  REGISTER: "v1/auth/register",

  LOGIN: "v1/auth/login",

  LOGOUT: "v1/auth/logout",

  // Website

  GET_WEBSITE_INFO: "v1/websites/",

  // Users
  GET_ALL_USERS: "v1/users",

  GET_USER_BY_ID: "v1/users/",

  CREATE_USER: "v1/users",

  UPDATE_USER: "v1/users/",

  DELETE_USER: "v1/users/",

  // Tours
  GET_ALL_TOURS: "v1/tours",

  GET_TOUR_BY_ID: "v1/tours/",

  DELETE_TOUR: "v1/tours/",

  // Hotels
  GET_ALL_HOTELS: "v1/hotels",

  GET_HOTEL_BY_ID: "v1/hotels/",

  UPDATE_HOTEL: "v1/hotels/",

  DELETE_HOTEL: "v1/hotels/",

  // Rooms
  CREATE_ROOM: "v1/rooms/hotels/",

  GET_ROOM_BY_ID: "v1/rooms/",

  UPDATE_ROOM: "v1/rooms/",

  DELETE_ROOM: "v1/rooms/",

  // Customer
  CREATE_CUSTOMER: "v1/customers",

  UPDATE_CUSTOMER: "v1/customers/",

  GET_INFO_CUSTOMER: "v1/users/",

  // Review
  CREATE_HOTEL_REVIEW: "v1/hotelReviews/create",

  GET_ALL_HOTEL_REVIEW: "v1/hotelReviews",

  GET_HOTEL_REVIEW_BY_HOTEL_ID: "v1/hotelReviews/",

  CREATE_TOUR_REVIEW: "v1/tourReviews/create",

  GET_TOUR_REVIEW_BY_TOUR_ID: "v1/tourReviews/",

  // Provinces
  GET_ALL_PROVINCES: "v1/provinces",

  // Wishlists
  GET_ALL_WISHLISTS_BY_USERID: "v1/wishlists/",

  CREATE_WISHLIST: "v1/wishlists",

  DELETE_WISHLIST: "v1/wishlists/",

  // Room Bookings
  GET_ALL_ROOM_BOOKINGS_BY_USERID: "v1/roomBookings/",

  GET_ALL_TOUR_BOOKINGS_BY_USERID: "v1/tourBookings/",

  TOUR_BOOKING_QUOTE: "v1/tourBookings/quote",

  CREATE_TOUR_BOOKING_WITH_PAYMENT_OPTION:
    "v1/tourBookings/create-with-payment-option",

  CREATE_PAYMENT_ORDER: "v1/payments/createOrder",

  MEMBERSHIP_STATUS: "v1/memberships/me",

  MEMBERSHIP_SETTINGS: "v1/memberships/settings",

  // Pass Tickets
  GET_PUBLIC_PASS_TICKET_LISTINGS: "v1/passTicketListings/public",

  GET_PASS_TICKET_LISTING_BY_ID: "v1/passTicketListings/public/",

  GET_MY_PASS_TICKET_LISTINGS: "v1/passTicketListings/my",

  GET_PASS_TICKET_ELIGIBLE_BOOKINGS: "v1/passTicketListings/eligible-bookings",

  CREATE_PASS_TICKET_LISTING: "v1/passTicketListings",

  CANCEL_PASS_TICKET_LISTING: "v1/passTicketListings/",

  CREATE_PASS_TICKET_ORDER: "v1/passTicketOrders",

  CONFIRM_PASS_TICKET_ORDER: "v1/passTicketOrders/",

  // Blogs
  GET_ALL_BLOGS: "v1/blogs",

  GET_BLOG_BY_ID: "v1/blogs/",
};

export const GOONG_MAP_KEY = "aYbfxXr0PAM8A6PWL0QzxozzhVW2Jh5u8cpatpVN";

export const API_KEY = "SCaIqymW5vCSNG158cOMc3VYYi6HOlsLCjfKwBgL";
