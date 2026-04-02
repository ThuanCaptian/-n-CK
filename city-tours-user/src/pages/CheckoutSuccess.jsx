import { useEffect, useMemo, useRef, useState } from "react";
import { Button, Col, Descriptions, Result, Row, Space, Tag } from "antd";
import { useLocation, useNavigate } from "react-router-dom";
import { useSelector } from "react-redux";
import axiosClient from "../services/AxiosClient";
import CustomText from "../components/common/CustomText";

const CHECKOUT_META_KEY = "tourBookingCheckoutMeta";

const formatCurrency = (value) =>
  new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value || 0);

const formatPayDate = (payDate) => {
  if (!payDate) return "-";

  const year = payDate.slice(0, 4);
  const month = payDate.slice(4, 6);
  const day = payDate.slice(6, 8);
  const hours = payDate.slice(8, 10);
  const minutes = payDate.slice(10, 12);
  const seconds = payDate.slice(12, 14);

  return `${hours}:${minutes}:${seconds} ${day}/${month}/${year}`;
};

export default function CheckoutSuccess() {
  const location = useLocation();
  const navigate = useNavigate();
  const userId = useSelector((state) => state.auth?.info?.id);
  const createTransactionRequested = useRef(false);
  const [transactionError, setTransactionError] = useState("");

  const searchParams = useMemo(
    () => new URLSearchParams(location.search),
    [location.search]
  );
  const bookingMode = searchParams.get("bookingMode") || "";
  const paymentMeta = useMemo(() => {
    const rawMeta = sessionStorage.getItem(CHECKOUT_META_KEY);
    if (!rawMeta) {
      return null;
    }

    try {
      return JSON.parse(rawMeta);
    } catch (error) {
      return null;
    }
  }, []);

  const paymentData = useMemo(
    () => ({
      transactionNo: searchParams.get("vnp_TransactionNo") || "",
      transactionStatus: searchParams.get("vnp_TransactionStatus") || "",
      responseCode: searchParams.get("vnp_ResponseCode") || "",
      bankCode: searchParams.get("vnp_BankCode") || "",
      bankTranNo: searchParams.get("vnp_BankTranNo") || "",
      cardType: searchParams.get("vnp_CardType") || "",
      amount: searchParams.get("vnp_Amount") || "",
      orderInfo: searchParams.get("vnp_OrderInfo") || "",
      payDate: searchParams.get("vnp_PayDate") || "",
    }),
    [searchParams]
  );

  const isBookFirst = bookingMode === "BOOK_FIRST";
  const isPaymentSuccess =
    paymentData?.transactionStatus === "00" && paymentData?.responseCode === "00";
  const paymentOption = paymentMeta?.paymentOption || "";

  useEffect(() => {
    if (
      isBookFirst ||
      !paymentData?.transactionNo ||
      !userId ||
      createTransactionRequested.current
    ) {
      return;
    }

    createTransactionRequested.current = true;

    const createTransaction = async () => {
      try {
        await axiosClient.post("v1/transactions", {
          userId,
          code: paymentData?.transactionNo,
          type:
            paymentOption === "DEPOSIT"
              ? "Booking tour deposit"
              : "Booking tour",
          bankCode: paymentData?.bankCode,
          bankTranNo: paymentData?.bankTranNo,
          cardType: paymentData?.cardType,
          amount: Number(paymentData?.amount || 0),
          content: paymentData?.orderInfo,
          payDate: paymentData?.payDate,
          paymentStatus: isPaymentSuccess ? "SUCCESS" : "FAILED",
          transactionStatus:
            paymentData?.transactionStatus === "00" ? "COMPLETED" : "FAILED",
        });

        sessionStorage.removeItem(CHECKOUT_META_KEY);
      } catch (error) {
        setTransactionError(
          error?.data?.message ||
            error?.message ||
            "Không thể ghi nhận giao dịch."
        );
      }
    };

    createTransaction();
  }, [isBookFirst, isPaymentSuccess, paymentData, paymentOption, userId]);

  const resultTitle = isBookFirst
    ? "Đặt trước thành công"
    : isPaymentSuccess
    ? paymentOption === "DEPOSIT"
      ? "Thanh toán cọc thành công"
      : "Thanh toán thành công"
    : "Thanh toán thất bại";

  const resultSubtitle = isBookFirst
    ? "Booking ưu tiên VIP đã được tạo. Bạn có thể xem lại trong mục Tour Bookings."
    : isPaymentSuccess
    ? paymentOption === "DEPOSIT"
      ? "Hệ thống đã ghi nhận khoản cọc của bạn."
      : "Hệ thống đã ghi nhận thanh toán tour."
    : "Giao dịch chưa hoàn tất. Bạn có thể thử lại hoặc kiểm tra trong lịch sử booking.";

  const resultStatus = isBookFirst ? "success" : isPaymentSuccess ? "success" : "error";

  return (
    <>
      <Row
        style={{
          width: "100%",
          height: "110px",
        }}
      />

      <Row
        justify="center"
        style={{
          width: "100%",
          background: "var(--bg-gray-light)",
          padding: "24px 0 40px",
        }}
      >
        <Col xs={23} lg={16}>
          <Result
            status={resultStatus}
            title={resultTitle}
            subTitle={resultSubtitle}
            extra={[
              <Button key="home" onClick={() => navigate("/")}>
                Về trang chủ
              </Button>,
              <Button
                key="bookings"
                type="primary"
                onClick={() => navigate("/tour/bookings")}
              >
                Xem Tour Bookings
              </Button>,
            ]}
          />

          <Row
            style={{
              background: "var(--white)",
              borderRadius: "8px",
              padding: "24px",
            }}
          >
            <Col span={24}>
              <Space direction="vertical" size={16} style={{ width: "100%" }}>
                <Descriptions
                  title="Thông tin xử lý"
                  column={1}
                  bordered
                  size="middle"
                >
                  <Descriptions.Item label="Booking option">
                    {paymentOption || bookingMode || "-"}
                  </Descriptions.Item>
                  <Descriptions.Item label="Trả ngay">
                    {formatCurrency(
                      paymentMeta?.amountToPayNow ||
                        (paymentData?.amount ? Number(paymentData?.amount) / 100 : 0)
                    )}
                  </Descriptions.Item>
                  <Descriptions.Item label="Còn lại">
                    {formatCurrency(paymentMeta?.remainingAmount)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Booking ID">
                    {paymentMeta?.bookingId || searchParams.get("bookingId") || "-"}
                  </Descriptions.Item>
                </Descriptions>

                {!isBookFirst && (
                  <Descriptions
                    title="Thông tin giao dịch"
                    column={1}
                    bordered
                    size="middle"
                  >
                    <Descriptions.Item label="Mã giao dịch">
                      {paymentData?.transactionNo || "-"}
                    </Descriptions.Item>
                    <Descriptions.Item label="Ngân hàng">
                      {paymentData?.bankCode || "-"}
                    </Descriptions.Item>
                    <Descriptions.Item label="Loại thẻ">
                      {paymentData?.cardType || "-"}
                    </Descriptions.Item>
                    <Descriptions.Item label="Order info">
                      {paymentData?.orderInfo || "-"}
                    </Descriptions.Item>
                    <Descriptions.Item label="Thời gian thanh toán">
                      {formatPayDate(paymentData?.payDate)}
                    </Descriptions.Item>
                    <Descriptions.Item label="Trạng thái">
                      <Tag color={isPaymentSuccess ? "green" : "red"}>
                        {isPaymentSuccess ? "SUCCESS" : "FAILED"}
                      </Tag>
                    </Descriptions.Item>
                  </Descriptions>
                )}

                {transactionError && (
                  <Tag color="error" style={{ padding: "8px 12px" }}>
                    {transactionError}
                  </Tag>
                )}
              </Space>
            </Col>
          </Row>
        </Col>
      </Row>
    </>
  );
}
