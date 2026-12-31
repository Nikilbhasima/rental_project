import type { BillType, Payment, RoomStatus } from "../../api/types";

// Mirrors backend PaymentDtos (envelope unwrapped in paymentApi).
export type RentPaymentStatus = "paid" | "partly_paid" | "unpaid";

export interface SummaryLine {
  totalBilled: number;
  paid: number;
  pending: number;
}

export interface MonthlyRentRow {
  id: number;
  month: string; // "2026-11"
  rentDue: number;
  paid: number;
  pending: number;
  status: RentPaymentStatus;
}

// GET /api/room/{roomId}/current-payment-summary (and the tenancy variant).
// Rent rows are created at assign time: the move-in month is pro-rated per day
// when the tenant moves in mid-month, and advancePaid is applied oldest-first.
export interface PaymentSummary {
  tenancyId: number;
  roomId: number;
  roomName: string;
  roomStatus: RoomStatus;
  tenantId: number;
  tenantName: string;
  startDate: string; // ISO date
  endDate: string | null;
  advancePaid: number;
  rent: SummaryLine;
  electricity: SummaryLine;
  water: SummaryLine;
  total: SummaryLine;
  monthlyRent: MonthlyRentRow[];
  payments: Payment[];
  paymentLog: PaymentLog[];
}

export type PaymentLogType =
  | "advance_received"
  | "advance_applied"
  | "rent_payment"
  | "bill_added"
  | "bill_updated"
  | "bill_payment"
  | "bill_paid"
  | "bill_unpaid";

// One entry of the payment log, newest first: money received and how it was applied.
export interface PaymentLog {
  id: number;
  date: string; // ISO date
  type: PaymentLogType;
  amount: number;
  month: string | null; // "2026-11", null for advance receipts
  billType: BillType | null;
  paymentId: number | null;
}

export interface RecordRentPaymentRequest {
  tenancyId: number;
  month: string;
  amount: number;
}

// One payment spread across several months' rent (or utility bills):
// smallest pending amount is paid first.
export interface RecordBulkPaymentRequest {
  tenancyId: number;
  amount: number;
}

export interface RecordAdvanceRequest {
  tenancyId: number;
  amount: number;
  date?: string; // ISO date; omitted = today
}

export interface AddBillRequest {
  tenancyId: number;
  month: string;
  type: BillType;
  amount: number;
  paid: boolean;
}

export interface UpdateBillRequest {
  paymentId: number;
  type: BillType;
  amount?: number;
  paid?: boolean;
  paidAmount?: number; // payment received now (partial allowed)
}
