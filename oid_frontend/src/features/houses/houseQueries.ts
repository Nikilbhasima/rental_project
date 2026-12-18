import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { AxiosError } from "axios";
import { fetchHouses, createHouse, addFlat, getFlatList, getHouseWithFlat, createRoom } from "./houseApi";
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

  // Generics <TData, TError, TVariables>: typing TError as AxiosError makes
  // error.response?.data?.message type-safe in components (backend error
  // body is { success, httpCode, message, errors }; we only need message).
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

export function useHouseWithFlat(){
  return useQuery({
    queryKey:["houseWithFlat"],
    queryFn:()=>getHouseWithFlat()
  })
}