import { useEffect } from "react";
import {
  Alert,
  Button,
  Card,
  Col,
  Descriptions,
  Row,
  Statistic,
  Tag,
  message,
} from "antd";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate, useParams } from "react-router-dom";
import Loading from "../components/common/Loading";
import CustomText from "../components/common/CustomText";
import PassTicketCoverImage from "../components/passTickets/PassTicketCoverImage";
import {
  clearPassTicketState,
  createPassTicketOrder,
  getPassTicketListingById,
} from "../features/passTickets/PassTicketSlice";
import {
  formatPassTicketDate,
  formatVnd,
  getPassTicketStatusColor,
  getPassTicketStatusLabel,
  getRemainingMs,
} from "../utils/passTicket";

export default function PassTicketDetail() {
  const { listingId } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const isLoggedIn = useSelector((state) => Boolean(state.auth?.info?.sub));
  const customerId = useSelector((state) => state.customer?.info?.id);
  const listing = useSelector((state) => state.passTickets?.selectedListing);
  const isLoading = useSelector((state) => state.passTickets?.isLoading);
  const isSubmitting = useSelector((state) => state.passTickets?.isSubmitting);
  const error = useSelector((state) => state.passTickets?.error);

  useEffect(() => {
    dispatch(getPassTicketListingById(listingId));
  }, [dispatch, listingId]);

  useEffect(() => {
    if (error) {
      message.error(error);
      dispatch(clearPassTicketState());
    }
  }, [dispatch, error]);

  const isOwner = Boolean(customerId && customerId === listing?.sellerCustomerId);
  const canBuy = isLoggedIn && !isOwner && listing?.status === "LISTED";

  const handleBuy = async () => {
    if (!isLoggedIn) {
      navigate("/login");
      return;
    }

    const result = await dispatch(
      createPassTicketOrder({ listingId: Number(listingId) })
    );

    const order = result?.payload?.data;
    const actionError = result?.payload?.error;

    if (actionError) {
      message.error(actionError?.message || "Không tạo được đơn hàng");
      return;
    }

    if (order?.id && order?.paymentUrl) {
      sessionStorage.setItem("passTicketPendingOrderId", String(order.id));
      sessionStorage.setItem("passTicketPendingListingId", String(listingId));
      window.location.href = order.paymentUrl;
    }
  };

  if (isLoading && !listing) {
    return <Loading />;
  }

  return (
    <>
      <Row style={{ width: "100%", height: "110px" }}></Row>

      <Row
        justify="center"
        style={{
          width: "100%",
          background: "var(--bg-gray-light)",
          minHeight: "60vh",
          padding: "40px 0",
        }}
      >
        <Row style={{ width: "1320px", maxWidth: "100%", padding: "0 16px" }}>
          <Col span={24} style={{ marginBottom: "24px" }}>
            <CustomText size={"28px"} weight={"700"} color={"var(--gray-text)"}>
              Chi tiết vé pass
            </CustomText>
          </Col>

          <Col xs={24} lg={14}>
            <Card bordered={false} style={{ borderRadius: "12px" }}>
              <div style={{ marginBottom: "24px" }}>
                <PassTicketCoverImage
                  src={listing?.thumbnail}
                  alt={listing?.tourName}
                  height={360}
                  borderRadius={12}
                />
              </div>

              <Row justify="space-between" style={{ marginBottom: "16px" }}>
                <CustomText
                  size={"24px"}
                  weight={"700"}
                  color={"var(--gray-text)"}
                >
                  {listing?.tourName}
                </CustomText>
                <Tag color={getPassTicketStatusColor(listing?.status)}>
                  {getPassTicketStatusLabel(listing?.status)}
                </Tag>
              </Row>

              {listing?.note ? (
                <Alert
                  type="info"
                  showIcon
                  message="Ghi chú từ người bán"
                  description={listing?.note}
                  style={{ marginBottom: "24px" }}
                />
              ) : null}

              <Descriptions bordered column={1}>
                <Descriptions.Item label="Booking gốc">
                  {listing?.bookingCode}
                </Descriptions.Item>
                <Descriptions.Item label="Mã tour">
                  {listing?.tourCode}
                </Descriptions.Item>
                <Descriptions.Item label="Khởi hành">
                  {formatPassTicketDate(listing?.startTime)}
                </Descriptions.Item>
                <Descriptions.Item label="Người bán">
                  {listing?.sellerName}
                </Descriptions.Item>
                <Descriptions.Item label="Số lượng khách">
                  {listing?.adults || 0} người lớn, {listing?.children || 0} trẻ em,{" "}
                  {listing?.baby || 0} em bé
                </Descriptions.Item>
              </Descriptions>
            </Card>
          </Col>

          <Col xs={24} lg={10}>
            <Card bordered={false} style={{ borderRadius: "12px" }}>
              <Statistic.Countdown
                title="Còn lại để giao dịch"
                value={Date.now() + getRemainingMs(listing?.startTime)}
                format="D[d] HH[h] mm[m] ss[s]"
                valueStyle={{ color: "var(--green-dark)" }}
              />

              <Row style={{ marginTop: "24px", marginBottom: "16px" }}>
                <Col span={24}>
                  <CustomText
                    size={"14px"}
                    weight={"500"}
                    color={"var(--gray-text)"}
                    isStrikethrough={true}
                  >
                    Giá gốc: {formatVnd(listing?.originalAmount)}
                  </CustomText>
                </Col>
                <Col span={24}>
                  <CustomText size={"30px"} weight={"700"} color={"var(--pink)"}>
                    {formatVnd(listing?.passAmount)}
                  </CustomText>
                </Col>
              </Row>

              {!isLoggedIn && (
                <Alert
                  type="warning"
                  showIcon
                  message="Cần đăng nhập để mua vé pass"
                  style={{ marginBottom: "16px" }}
                />
              )}

              {isOwner && (
                <Alert
                  type="info"
                  showIcon
                  message="Đây là listing của bạn"
                  description="Bạn không thể tự mua lại listing này."
                  style={{ marginBottom: "16px" }}
                />
              )}

              {listing?.status !== "LISTED" && (
                <Alert
                  type="warning"
                  showIcon
                  message={`Listing đang ở trạng thái ${getPassTicketStatusLabel(
                    listing?.status
                  )}`}
                  style={{ marginBottom: "16px" }}
                />
              )}

              <Button
                type="primary"
                size="large"
                loading={isSubmitting}
                disabled={!canBuy}
                onClick={handleBuy}
                style={{
                  width: "100%",
                  background: "var(--green-dark)",
                  borderColor: "var(--green-dark)",
                }}
              >
                Mua vé pass
              </Button>
            </Card>
          </Col>
        </Row>
      </Row>
    </>
  );
}
