import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { fetchHouses, createHouse, addFlat, getFlatList } from "./houseApi";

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

  return useMutation({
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

  return useMutation({
    mutationFn: addFlat,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["flats"],
      });
    },
  });
}

export function useFlats(houseId: number) {
  return useQuery({
    queryKey: ["flats", houseId],
    queryFn: () => getFlatList(houseId),
  });
}