import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { AxiosError } from "axios";
import {
  fetchHouses,
  createHouse,
  addFlat,
  getFlatList,
  getHouseWithFlat,
  createRoom,
  fetchRoomList,
  fetchUnassignedRoom,
  fetchRoomDetailById,
  updateRoomPrice,
  fetchPriceHistory,
  fetchPastTenant,
} from "./houseApi";
import type { AddFlat, CreateHouse, CreatedFlat, CreatedHouse } from "./houseTypes";
import type { Room } from "../../api/types";

export function useHouses() {
  return useQuery({
    queryKey: ["houses"],
    queryFn: fetchHouses,
    staleTime: 0,
    gcTime: 0,
  });
}

export function useCreateHouse() {
  const queryClient = useQueryClient();

  return useMutation<CreatedHouse, AxiosError<{ message: string }>, CreateHouse>({
    mutationFn: createHouse,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["houses"],
      });
    },
  });
}

export function useAddFlat() {
  const queryClient = useQueryClient();

  return useMutation<CreatedFlat, AxiosError<{ message: string }>, AddFlat>({
    mutationFn: addFlat,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["flats"],
      });
    },
  });
}

export function useFlats(houseId: number | null) {
  return useQuery({
    queryKey: ["flats", houseId],
    // Safe: the query only runs when houseId is not null (enabled below).
    queryFn: () => getFlatList(houseId as number),
    enabled: houseId !== null,
  });
}

export function useCreateRoom() {
  const queryClient = useQueryClient();

  // Variables are the FormData built in AddRoomForm.handleSubmit. On success
  // refresh the houses list (room counts change); errors are AxiosError so
  // components can read the backend's {message} from error.response.data.
  return useMutation<Room, AxiosError<{ message: string }>, FormData>({
    mutationFn: createRoom,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["houses"],
      });
    },
  });
}

export function useHouseWithFlat() {
  return useQuery({
    queryKey: ["unassignRoomList"],
    queryFn: () => getHouseWithFlat(),
  });
}

export function useFetchRoomList(flatId: number) {
  return useQuery({
    // Key must NOT be ["flats", flatId]: useFlats caches Flat[] under
    // ["flats", houseId] — same shape, different id meaning, colliding payloads.
    queryKey: ["rooms", flatId],
    queryFn: () => fetchRoomList(flatId),
    staleTime: 0,
    gcTime: 0,
  });
}

export function useUnassignRoomList(houseId: number) {
  return useQuery({
    queryKey: ["unassignRooms", houseId],
    queryFn: () => fetchUnassignedRoom(houseId),
    staleTime: 0,
    gcTime: 0,
  });
}

export function useFetchRoomById(roomId: number) {
  return useQuery({
    queryKey: ["room", roomId],
    queryFn: () => fetchRoomDetailById(roomId),
    staleTime: 0,
    gcTime: 0,
  });
}

export function useUpdateRoomPrice() {
  const queryClient = useQueryClient();
  return useMutation<
    void,
    AxiosError<{ message: string }>,
    { rentPrice: number; roomId: number }
  >({
    mutationFn: updateRoomPrice,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["room"],
      });

      queryClient.invalidateQueries({
        queryKey: ["rooms"],
      });
    },
  });
}

export function useFetchPriceHistory(roomId: number) {
  return useQuery({
    queryKey: ["price_history", roomId],
    queryFn: () => fetchPriceHistory(roomId),
    staleTime: 0,
    gcTime: 0,
  });
}


export function useFetchPastTenant(roomId:number){
    return useQuery({
    queryKey: ["past_tenant", roomId],
    queryFn: () => fetchPastTenant(roomId),
    staleTime: 0,
    gcTime: 0,
  });
}