
import {
  useGetRoomsQuery, useAddRoomMutation, useUpdateRoomMutation, useDeleteRoomMutation,
  useGetDiningQuery, useAddDiningMutation, useUpdateDiningMutation, useDeleteDiningMutation,
  useGetExperiencesQuery, useAddExperienceMutation, useUpdateExperienceMutation, useDeleteExperienceMutation,
  useGetOffersQuery, useAddOfferMutation, useUpdateOfferMutation, useDeleteOfferMutation,
  useGetBookingsQuery, useAddBookingMutation, useUpdateBookingMutation, useDeleteBookingMutation,
  useGetUsersQuery, useAddUserMutation, useUpdateUserMutation, useDeleteUserMutation,
} from "../../../store/apiSlice";

export const sectionHooks = {
  rooms: {
    useGetAll: useGetRoomsQuery,
    useAdd: useAddRoomMutation,
    useUpdate: useUpdateRoomMutation,
    useDelete: useDeleteRoomMutation,
  },
  dining: {
    useGetAll: useGetDiningQuery,
    useAdd: useAddDiningMutation,
    useUpdate: useUpdateDiningMutation,
    useDelete: useDeleteDiningMutation,
  },
  experiences: {
    useGetAll: useGetExperiencesQuery,
    useAdd: useAddExperienceMutation,
    useUpdate: useUpdateExperienceMutation,
    useDelete: useDeleteExperienceMutation,
  },
  offers: {
    useGetAll: useGetOffersQuery,
    useAdd: useAddOfferMutation,
    useUpdate: useUpdateOfferMutation,
    useDelete: useDeleteOfferMutation,
  },
  bookings: {
    useGetAll: useGetBookingsQuery,
    useAdd: useAddBookingMutation,
    useUpdate: useUpdateBookingMutation,
    useDelete: useDeleteBookingMutation,
  },
  users: {
    useGetAll: useGetUsersQuery,
    useAdd: useAddUserMutation,
    useUpdate: useUpdateUserMutation,
    useDelete: useDeleteUserMutation,
  },
};
