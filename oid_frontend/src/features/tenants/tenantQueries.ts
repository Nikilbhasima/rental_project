import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { AxiosError } from "axios";
import { fetchAllTenant, registerTenant, useAssignRoom } from "./tenantApi";
import type { CreateTenant, CreatedTenant } from "../../api/types";
import type { AddTenant } from "../houses/houseTypes";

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

export function useGetAllTenant() {
  return useQuery({
    queryKey: ["tenantList"],
    queryFn: fetchAllTenant,
    staleTime: 0,
    gcTime: 0,
  });
}

export function useAssignTenant() {
  const queryClient = useQueryClient();

  return useMutation<
    { assigned: number },
    AxiosError<{ message: string }>,
    { tenantId: number; payload: AddTenant }
  >({
    mutationFn: useAssignRoom,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["houses"],
      });

      queryClient.invalidateQueries({
        queryKey: ["unassignRoomList"], 
      });

      // The room is now rented and its Current Payment tab exists (monthly rent
      // rows + advance are created by the backend at assignment).
      queryClient.invalidateQueries({
        queryKey: ["rooms"],
      });

      queryClient.invalidateQueries({
        queryKey: ["room"],
      });

      queryClient.invalidateQueries({
        queryKey: ["current_payment_summary"],
      });

      queryClient.invalidateQueries({
        queryKey: ["tenantList"],
      });
    },
  });
}
