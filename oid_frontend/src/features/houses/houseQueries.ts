import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { fetchHouses, createHouse } from "./houseApi";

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