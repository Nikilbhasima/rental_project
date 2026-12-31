import axiosInstance from "../../auth/axiosInstance";
import { BASE_URL } from "../../lib/config";
import type { ApiResponse, Payment, RoomPaymentRow } from "../../api/types";
import type {
  AddBillRequest,
  PaymentSummary,
  RecordAdvanceRequest,
  RecordBulkPaymentRequest,
  RecordRentPaymentRequest,
  UpdateBillRequest,
} from "./paymentTypes";

const ROOM_BASE_URL = `${BASE_URL}/api/room`;
const TENANCY_BASE_URL = `${BASE_URL}/api/tenancies`;
const PAYMENT_BASE_URL = `${BASE_URL}/api/payments`;

export async function fetchCurrentPaymentSummary(
  roomId: number,
): Promise<PaymentSummary> {
  const response = await axiosInstance.get<ApiResponse<PaymentSummary>>(
    `${ROOM_BASE_URL}/${roomId}/current-payment-summary`,
  );
  return response?.data?.data;
}

// Owner room "Payment history" tab: every monthly payment row for this room,
// across all tenants who ever rented it, newest month first.
export async function fetchRoomPaymentHistory(
  roomId: number,
): Promise<RoomPaymentRow[]> {
  const response = await axiosInstance.get<ApiResponse<RoomPaymentRow[]>>(
    `${ROOM_BASE_URL}/${roomId}/payment-history`,
  );
  return response?.data?.data ?? [];
}

export async function recordRentPayment({
  tenancyId,
  month,
  amount,
}: RecordRentPaymentRequest): Promise<void> {
  await axiosInstance.post(`${TENANCY_BASE_URL}/${tenancyId}/rent-payments`, {
    month,
    amount,
  });
}

export async function recordBulkRentPayment({
  tenancyId,
  amount,
}: RecordBulkPaymentRequest): Promise<void> {
  await axiosInstance.post(`${TENANCY_BASE_URL}/${tenancyId}/rent-payments/bulk`, {
    amount,
  });
}

export async function recordBulkUtilityPayment({
  tenancyId,
  amount,
}: RecordBulkPaymentRequest): Promise<void> {
  await axiosInstance.post(`${TENANCY_BASE_URL}/${tenancyId}/utility-payments`, {
    amount,
  });
}

export async function recordAdvancePayment({
  tenancyId,
  amount,
  date,
}: RecordAdvanceRequest): Promise<void> {
  await axiosInstance.post(`${TENANCY_BASE_URL}/${tenancyId}/advance-payments`, {
    amount,
    ...(date ? { date } : {}),
  });
}

export async function addBill({
  tenancyId,
  month,
  type,
  amount,
  paid,
}: AddBillRequest): Promise<void> {
  await axiosInstance.post(`${TENANCY_BASE_URL}/${tenancyId}/bills`, {
    month,
    type,
    amount,
    paid,
  });
}

export async function updateBill({
  paymentId,
  type,
  amount,
  paid,
  paidAmount,
}: UpdateBillRequest): Promise<Payment> {
  const response = await axiosInstance.patch<ApiResponse<Payment>>(
    `${PAYMENT_BASE_URL}/${paymentId}/bills/${type}`,
    {
      ...(amount !== undefined ? { amount } : {}),
      ...(paid !== undefined ? { paid } : {}),
      ...(paidAmount !== undefined ? { paidAmount } : {}),
    },
  );
  return response?.data?.data;
}
