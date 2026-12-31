import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { AxiosError } from "axios";
import {
  addBill,
  fetchCurrentPaymentSummary,
  fetchRoomPaymentHistory,
  recordAdvancePayment,
  recordBulkRentPayment,
  recordBulkUtilityPayment,
  recordRentPayment,
  updateBill,
} from "./paymentApi";
import type {
  AddBillRequest,
  RecordAdvanceRequest,
  RecordBulkPaymentRequest,
  RecordRentPaymentRequest,
  UpdateBillRequest,
} from "./paymentTypes";
import type { Payment } from "../../api/types";

// Same shape as the house queries: staleTime/gcTime 0 so reopening the room
// modal (e.g. right after assigning a tenant) always refetches fresh totals.
export function useCurrentPaymentSummary(roomId: number) {
  return useQuery({
    queryKey: ["current_payment_summary", roomId],
    queryFn: () => fetchCurrentPaymentSummary(roomId),
    staleTime: 0,
    gcTime: 0,
  });
}

export function useRoomPaymentHistory(roomId: number) {
  return useQuery({
    queryKey: ["room_payment_history", roomId],
    queryFn: () => fetchRoomPaymentHistory(roomId),
    staleTime: 0,
    gcTime: 0,
  });
}

export function useRecordRentPayment() {
  const queryClient = useQueryClient();

  return useMutation<void, AxiosError<{ message: string }>, RecordRentPaymentRequest>({
    mutationFn: recordRentPayment,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["current_payment_summary"],
      });
    },
  });
}

export function useRecordBulkRentPayment() {
  const queryClient = useQueryClient();

  return useMutation<void, AxiosError<{ message: string }>, RecordBulkPaymentRequest>({
    mutationFn: recordBulkRentPayment,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["current_payment_summary"],
      });
    },
  });
}

export function useRecordBulkUtilityPayment() {
  const queryClient = useQueryClient();

  return useMutation<void, AxiosError<{ message: string }>, RecordBulkPaymentRequest>({
    mutationFn: recordBulkUtilityPayment,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["current_payment_summary"],
      });
    },
  });
}

export function useRecordAdvancePayment() {
  const queryClient = useQueryClient();

  return useMutation<void, AxiosError<{ message: string }>, RecordAdvanceRequest>({
    mutationFn: recordAdvancePayment,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["current_payment_summary"],
      });
    },
  });
}

export function useAddBill() {
  const queryClient = useQueryClient();

  return useMutation<void, AxiosError<{ message: string }>, AddBillRequest>({
    mutationFn: addBill,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["current_payment_summary"],
      });
    },
  });
}

export function useUpdateBill() {
  const queryClient = useQueryClient();

  return useMutation<Payment, AxiosError<{ message: string }>, UpdateBillRequest>({
    mutationFn: updateBill,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["current_payment_summary"],
      });
    },
  });
}
