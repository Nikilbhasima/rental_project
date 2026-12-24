import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { AxiosError } from "axios";
import { fetchAllTenant, registerTenant } from "./tenantApi";
import type { CreateTenant, CreatedTenant } from "../../api/types";

export function useRegisterTenant() {
  const queryClient = useQueryClient();

  return useMutation<CreatedTenant, AxiosError<{ message: string }>, CreateTenant>({
    mutationFn: registerTenant,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["tenants"],
      });
    },
  });
}


export function useGetAllTenant(){
  return useQuery({
    queryKey:["tenantList"],
    queryFn:fetchAllTenant,
    staleTime: 0,
    gcTime: 0,
  })
}