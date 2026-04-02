import { useEffect, useState } from "react";
import { Button, Result, Row, message } from "antd";
import { Link, useSearchParams } from "react-router-dom";
import { useDispatch } from "react-redux";
import {
  clearPassTicketState,
  confirmPassTicketOrder,
} from "../features/passTickets/PassTicketSlice";

export default function PassTicketPaymentResult() {
  const dispatch = useDispatch();
  const [searchParams] = useSearchParams();
  const [isConfirming, setIsConfirming] = useState(true);
  const [resultState, setResultState] = useState({
    status: "info",
    title: "Đang xác nhận giao dịch...",
    subTitle: "Hệ thống đang xử lý kết quả thanh toán pass vé.",
  });

  useEffect(() => {
    const orderId = sessionStorage.getItem("passTicketPendingOrderId");

    if (!orderId) {
      setResultState({
        status: "warning",
        title: "Không tìm thấy đơn hàng pass vé",
        subTitle: "Hãy quay lại Khu Vé và tạo giao dịch mới.",
      });
      setIsConfirming(false);
      return;
    }

    const payload = {
      transactionCode: searchParams.get("vnp_TransactionNo") || "",
      bankCode: searchParams.get("vnp_BankCode") || "",
      bankTranNo: searchParams.get("vnp_BankTranNo") || "",
      cardType: searchParams.get("vnp_CardType") || "",
      amount: Number(searchParams.get("vnp_Amount") || 0),
      orderInfo: searchParams.get("vnp_OrderInfo") || "",
      payDate: searchParams.get("vnp_PayDate") || "",
      responseCode: searchParams.get("vnp_ResponseCode") || "",
      transactionStatus: searchParams.get("vnp_TransactionStatus") || "",
    };

    dispatch(confirmPassTicketOrder({ orderId: Number(orderId), data: payload }))
      .then((result) => {
        const actionError = result?.payload?.error;

        if (actionError) {
          setResultState({
            status: "error",
            title: "Xác nhận thanh toán thất bại",
            subTitle:
              actionError?.message ||
              "Giao dịch pass vé không thể được xác nhận.",
          });
          return;
        }

        const isSuccess =
          payload.responseCode === "00" && payload.transactionStatus === "00";

        setResultState({
          status: isSuccess ? "success" : "warning",
          title: isSuccess ? "Mua vé pass thành công" : "Thanh toán không thành công",
          subTitle: isSuccess
            ? "Booking đã được chuyển cho bạn. Bạn có thể xem trong trang Tour Bookings."
            : "Đơn hàng đã được cập nhật theo kết quả thanh toán.",
        });

        if (isSuccess) {
          message.success("Giao dịch pass vé đã hoàn tất");
        }
      })
      .finally(() => {
        sessionStorage.removeItem("passTicketPendingOrderId");
        sessionStorage.removeItem("passTicketPendingListingId");
        dispatch(clearPassTicketState());
        setIsConfirming(false);
      });
  }, [dispatch, searchParams]);

  return (
    <>
      <Row style={{ width: "100%", height: "110px" }}></Row>
      <Row
        justify="center"
        style={{
          minHeight: "60vh",
          background: "var(--bg-gray-light)",
          padding: "40px 16px",
        }}
      >
        <Result
          status={isConfirming ? "info" : resultState.status}
          title={resultState.title}
          subTitle={resultState.subTitle}
          extra={[
            <Button type="primary" key="marketplace">
              <Link to="/pass-tickets">Về Khu Vé</Link>
            </Button>,
            <Button key="bookings">
              <Link to="/tour/bookings">Tour Bookings</Link>
            </Button>,
          ]}
        />
      </Row>
    </>
  );
}
