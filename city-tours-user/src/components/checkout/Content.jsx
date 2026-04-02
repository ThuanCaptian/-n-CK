import { useEffect, useMemo, useState } from "react";
import {
  Alert,
  Breadcrumb,
  Button,
  Card,
  Col,
  Descriptions,
  Divider,
  Radio,
  Result,
  Row,
  Space,
  Spin,
  Tag,
  Typography,
  notification,
} from "antd";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import {
  faArrowLeft,
  faCalendar,
  faCrown,
  faLocationDot,
  faTicket,
} from "@fortawesome/free-solid-svg-icons";
import { Link, useNavigate } from "react-router-dom";
import { useDispatch, useSelector } from "react-redux";
import CustomText from "../common/CustomText";
import { getInfoCustomer } from "../../features/customer/CustomerSlice";
import {
  clearBookingQuote,
  clearMembershipState,
  createTourBookingWithPaymentOption,
  getMembershipSettings,
  getMembershipStatus,
  quoteTourBooking,
} from "../../features/membership/MembershipSlice";
import paymentApi from "../../services/payment/PaymentApi";

const { Paragraph, Text } = Typography;
const CHECKOUT_META_KEY = "tourBookingCheckoutMeta";

const PAYMENT_OPTION_LABELS = {
  DEPOSIT: "Cọc",
  FULL: "Trả full",
  BOOK_FIRST: "Đặt trước",
};

const formatCurrency = (value) =>
  new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value || 0);

export default function Content({ tour }) {
  const navigate = useNavigate();
  const dispatch = useDispatch();

  const tourBookingData = useSelector((state) => state.tours?.tourBooking);
  const userId = useSelector((state) => state.auth?.info?.id);
  const username = useSelector((state) => state.auth?.info?.sub);
  const customerInfo = useSelector((state) => state.customer?.info);
  const membershipStatus = useSelector((state) => state.membership?.statusInfo);
  const membershipSettings = useSelector((state) => state.membership?.settings);
  const bookingQuote = useSelector((state) => state.membership?.bookingQuote);
  const isLoading = useSelector((state) => state.membership?.isLoading);
  const isSubmitting = useSelector((state) => state.membership?.isSubmitting);
  const membershipError = useSelector((state) => state.membership?.error);

  const [selectedPaymentOption, setSelectedPaymentOption] = useState("");

  useEffect(() => {
    if (!userId || !username) {
      navigate("/login");
      return;
    }

    if (!customerInfo) {
      dispatch(getInfoCustomer(userId));
    }

    dispatch(getMembershipStatus());
    dispatch(getMembershipSettings());

    return () => {
      dispatch(clearBookingQuote());
      dispatch(clearMembershipState());
    };
  }, [customerInfo, dispatch, navigate, userId, username]);

  useEffect(() => {
    if (!tourBookingData || !userId) {
      return;
    }

    dispatch(
      quoteTourBooking({
        tourId: tourBookingData?.tourId,
        startTime: tourBookingData?.startTime,
        adults: tourBookingData?.adults,
        children: tourBookingData?.children,
        baby: tourBookingData?.baby,
      })
    );
  }, [dispatch, tourBookingData, userId]);

  useEffect(() => {
    if (!bookingQuote?.allowedPaymentOptions?.length) {
      setSelectedPaymentOption("");
      return;
    }

    if (
      !selectedPaymentOption ||
      !bookingQuote.allowedPaymentOptions.includes(selectedPaymentOption)
    ) {
      setSelectedPaymentOption(bookingQuote.allowedPaymentOptions[0]);
    }
  }, [bookingQuote, selectedPaymentOption]);

  const selectedQuote = useMemo(() => {
    return bookingQuote?.optionQuotes?.find(
      (item) => item?.paymentOption === selectedPaymentOption
    );
  }, [bookingQuote, selectedPaymentOption]);

  const vipBadgeColor = membershipStatus?.vip ? "gold" : "default";
  const vipLabel = membershipStatus?.vip ? "VIP" : "Thường";

  const handleCreateBooking = async () => {
    if (!tourBookingData || !selectedPaymentOption) {
      notification.error({
        message: "Thiếu dữ liệu booking",
        description: "Vui lòng chọn lại tour và thử lại.",
      });
      return;
    }

    const action = await dispatch(
      createTourBookingWithPaymentOption({
        tourId: tourBookingData?.tourId,
        startTime: tourBookingData?.startTime,
        adults: tourBookingData?.adults,
        children: tourBookingData?.children,
        baby: tourBookingData?.baby,
        paymentOption: selectedPaymentOption,
      })
    );

    if (!createTourBookingWithPaymentOption.fulfilled.match(action)) {
      notification.error({
        message: "Không thể tạo booking",
        description: action?.error?.message || "Đã xảy ra lỗi hệ thống.",
      });
      return;
    }

    if (action.payload?.error) {
      notification.error({
        message: "Không thể tạo booking",
        description:
          action.payload.error?.message || "Đã xảy ra lỗi hệ thống.",
      });
      return;
    }

    const booking = action.payload;

    if (!booking?.paymentRequired) {
      notification.success({
        message: "Đặt trước thành công",
        description: "Booking ưu tiên VIP đã được tạo thành công.",
      });
      navigate(
        `/checkout-success?bookingMode=BOOK_FIRST&bookingId=${booking?.id}`
      );
      return;
    }

    const checkoutMeta = {
      bookingId: booking?.id,
      paymentOption: booking?.paymentOption,
      amountToPayNow: booking?.amountToPayNow,
      totalAmount: booking?.amount,
      remainingAmount: booking?.remainingAmount,
      paymentOrderInfo: booking?.paymentOrderInfo,
    };

    sessionStorage.setItem(CHECKOUT_META_KEY, JSON.stringify(checkoutMeta));

    const paymentResponse = await paymentApi.createPaymentOrder({
      amount: booking?.amountToPayNow,
      orderInfo: booking?.paymentOrderInfo,
    });

    if (paymentResponse?.error) {
      notification.error({
        message: "Không thể tạo thanh toán",
        description:
          paymentResponse.error?.data?.message ||
          paymentResponse.error?.message ||
          "Đã xảy ra lỗi hệ thống.",
      });
      return;
    }

    window.location.href = paymentResponse;
  };

  if (!tourBookingData) {
    return (
      <Row justify="center" style={{ padding: "160px 0" }}>
        <Col xs={22} md={14} lg={10}>
          <Result
            status="warning"
            title="Không có dữ liệu checkout"
            subTitle="Bạn cần chọn lịch khởi hành và số lượng khách trước khi đặt tour."
            extra={
              <Button type="primary" onClick={() => navigate(`/tours/${tour?.id}`)}>
                Quay lại tour
              </Button>
            }
          />
        </Col>
      </Row>
    );
  }

  return (
    <>
      <Row
        style={{
          width: "100%",
          background: "white",
          borderBottom: "1px solid var(--border)",
        }}
        justify="center"
      >
        <Row
          style={{
            width: "1320px",
            maxWidth: "100%",
            padding: "12px 0",
          }}
        >
          <Breadcrumb
            items={[
              {
                title: (
                  <CustomText
                    size={"14px"}
                    weight={"400"}
                    color={"var(--black-text)"}
                    link={"/"}
                  >
                    <FontAwesomeIcon icon={faLocationDot} /> Home
                  </CustomText>
                ),
              },
              {
                title: (
                  <CustomText
                    size={"14px"}
                    weight={"400"}
                    color={"var(--black-text)"}
                    link={`/tours/${tour?.id}`}
                  >
                    Tour Detail
                  </CustomText>
                ),
              },
              {
                title: (
                  <CustomText
                    size={"14px"}
                    weight={"400"}
                    color={"var(--black-text)"}
                  >
                    Checkout
                  </CustomText>
                ),
              },
            ]}
          />
        </Row>
      </Row>

      <Row
        justify="center"
        style={{
          width: "100%",
          background: "var(--bg-gray-light)",
          padding: "40px 0",
        }}
      >
        <Row
          gutter={[20, 20]}
          style={{
            width: "1320px",
            maxWidth: "100%",
          }}
        >
          <Col xs={24} lg={15}>
            <Space direction="vertical" size={16} style={{ width: "100%" }}>
              <Card>
                <Space direction="vertical" size={8} style={{ width: "100%" }}>
                  <Space>
                    <Tag color={vipBadgeColor}>{vipLabel}</Tag>
                    <Tag color={membershipStatus?.vipSource === "AUTO" ? "blue" : "purple"}>
                      {membershipStatus?.vipSource === "AUTO"
                        ? "Auto"
                        : "Admin override"}
                    </Tag>
                  </Space>

                  <CustomText
                    size={"22px"}
                    weight={"600"}
                    color={"var(--gray-text)"}
                  >
                    Hạng thành viên và quyền đặt tour
                  </CustomText>

                  <Paragraph style={{ marginBottom: 0 }}>
                    {membershipStatus?.vip
                      ? "Bạn có thể chọn Đặt trước không cần cọc hoặc thanh toán full."
                      : `Bạn chưa đạt VIP. Hiện tại có thể cọc ${
                          membershipSettings?.depositPercent || 10
                        }% hoặc thanh toán full.`}
                  </Paragraph>

                  <Descriptions column={1} size="small">
                    <Descriptions.Item label="Tổng tour đã hoàn tất">
                      {membershipStatus?.totalCompletedTours || 0} /{" "}
                      {membershipStatus?.vipMinCompletedTours || 0}
                    </Descriptions.Item>
                    <Descriptions.Item label="Tổng giá trị đã hoàn tất">
                      {formatCurrency(membershipStatus?.totalCompletedAmount)} /{" "}
                      {formatCurrency(membershipStatus?.vipMinCompletedAmount)}
                    </Descriptions.Item>
                    <Descriptions.Item label="Còn thiếu để lên VIP">
                      {membershipStatus?.remainingToursToVip || 0} tour,{" "}
                      {formatCurrency(membershipStatus?.remainingAmountToVip)}
                    </Descriptions.Item>
                  </Descriptions>
                </Space>
              </Card>

              <Card title="Thông tin booking">
                <Descriptions column={1} bordered size="middle">
                  <Descriptions.Item label="Tour">
                    {tour?.name}
                  </Descriptions.Item>
                  <Descriptions.Item label="Ngày khởi hành">
                    {tourBookingData?.startTime}
                  </Descriptions.Item>
                  <Descriptions.Item label="Số lượng khách">
                    Người lớn: {tourBookingData?.adults || 0}, Trẻ em:{" "}
                    {tourBookingData?.children || 0}, Em bé:{" "}
                    {tourBookingData?.baby || 0}
                  </Descriptions.Item>
                  <Descriptions.Item label="Khách hàng">
                    {customerInfo?.customer?.name || customerInfo?.fullName || "-"}
                  </Descriptions.Item>
                  <Descriptions.Item label="Liên hệ">
                    {customerInfo?.customer?.phone || "Chưa cập nhật"} |{" "}
                    {customerInfo?.email || "-"}
                  </Descriptions.Item>
                </Descriptions>

                {!customerInfo?.customer?.phone && (
                  <Alert
                    style={{ marginTop: 16 }}
                    type="info"
                    showIcon
                    message="Bạn có thể đặt tour ngay. Tuy nhiên nên cập nhật số điện thoại trong hồ sơ để staff liên hệ nhanh hơn."
                  />
                )}
              </Card>

              <Card title="Chọn phương thức thanh toán">
                {membershipError && (
                  <Alert
                    type="error"
                    showIcon
                    message={membershipError}
                    style={{ marginBottom: 16 }}
                  />
                )}

                <Spin spinning={isLoading}>
                  <Radio.Group
                    value={selectedPaymentOption}
                    onChange={(event) =>
                      setSelectedPaymentOption(event.target.value)
                    }
                    style={{ width: "100%" }}
                  >
                    <Space direction="vertical" style={{ width: "100%" }}>
                      {bookingQuote?.optionQuotes?.map((optionQuote) => (
                        <Card
                          key={optionQuote?.paymentOption}
                          size="small"
                          style={{
                            width: "100%",
                            border:
                              selectedPaymentOption === optionQuote?.paymentOption
                                ? "1px solid var(--green-dark)"
                                : "1px solid var(--border)",
                          }}
                        >
                          <Radio value={optionQuote?.paymentOption}>
                            <Space direction="vertical" size={4}>
                              <Text strong>
                                {optionQuote?.paymentOption === "DEPOSIT"
                                  ? `Cọc ${bookingQuote?.depositPercent || 10}%`
                                  : optionQuote?.paymentOption === "BOOK_FIRST"
                                  ? "Đặt trước (ưu tiên member VIP)"
                                  : "Trả full"}
                              </Text>
                              <Text type="secondary">
                                Trả ngay:{" "}
                                {formatCurrency(optionQuote?.amountToPayNow)}
                              </Text>
                              <Text type="secondary">
                                Còn lại:{" "}
                                {formatCurrency(optionQuote?.remainingAmount)}
                              </Text>
                            </Space>
                          </Radio>
                        </Card>
                      ))}
                    </Space>
                  </Radio.Group>
                </Spin>
              </Card>
            </Space>
          </Col>

          <Col xs={24} lg={9}>
            <Space direction="vertical" size={16} style={{ width: "100%" }}>
              <Card
                title="Tóm tắt thanh toán"
                extra={
                  <Link to={`/tours/${tour?.id}`}>
                    <Space size={4}>
                      <FontAwesomeIcon icon={faArrowLeft} />
                      Quay lại tour
                    </Space>
                  </Link>
                }
              >
                <Space direction="vertical" size={12} style={{ width: "100%" }}>
                  <Descriptions column={1} size="small">
                    <Descriptions.Item label="Giá tour">
                      {formatCurrency(bookingQuote?.totalAmount)}
                    </Descriptions.Item>
                    <Descriptions.Item label="Tuỳ chọn">
                      {selectedPaymentOption
                        ? PAYMENT_OPTION_LABELS[selectedPaymentOption]
                        : "-"}
                    </Descriptions.Item>
                    <Descriptions.Item label="Trả ngay">
                      {formatCurrency(selectedQuote?.amountToPayNow)}
                    </Descriptions.Item>
                    <Descriptions.Item label="Còn lại">
                      {formatCurrency(selectedQuote?.remainingAmount)}
                    </Descriptions.Item>
                    <Descriptions.Item label="Ưu tiên VIP">
                      {selectedQuote?.vipPriority ? (
                        <Tag color="gold">Có</Tag>
                      ) : (
                        <Tag>Không</Tag>
                      )}
                    </Descriptions.Item>
                  </Descriptions>

                  <Divider style={{ margin: 0 }} />

                  <Card size="small" style={{ background: "#fafafa" }}>
                    <Space direction="vertical" size={6}>
                      <Text strong>Thông tin hệ thống sẽ lưu</Text>
                      <Text type="secondary">
                        Payment option: {selectedPaymentOption || "-"}
                      </Text>
                      <Text type="secondary">
                        VIP applied: {membershipStatus?.vip ? "Có" : "Không"}
                      </Text>
                      <Text type="secondary">
                        Deposit percent applied:{" "}
                        {selectedPaymentOption === "DEPOSIT"
                          ? `${bookingQuote?.depositPercent || 10}%`
                          : "0%"}
                      </Text>
                    </Space>
                  </Card>

                  <Button
                    type="primary"
                    size="large"
                    block
                    loading={isSubmitting}
                    disabled={!selectedPaymentOption}
                    onClick={handleCreateBooking}
                  >
                    {selectedPaymentOption === "BOOK_FIRST"
                      ? "Đặt trước ngay"
                      : "Tiếp tục thanh toán"}
                  </Button>
                </Space>
              </Card>

              <Card>
                <Space direction="vertical" size={8}>
                  <Text strong>
                    <FontAwesomeIcon icon={faCrown} /> Quy tắc thành viên
                  </Text>
                  <Text type="secondary">
                    VIP được đặt trước không cần cọc. Non-VIP cần cọc theo cấu
                    hình admin hoặc thanh toán full.
                  </Text>
                  <Text type="secondary">
                    Ngưỡng hiện tại:{" "}
                    {membershipStatus?.vipMinCompletedTours || 0} tour và{" "}
                    {formatCurrency(membershipStatus?.vipMinCompletedAmount)}.
                  </Text>
                </Space>
              </Card>
            </Space>
          </Col>
        </Row>
      </Row>
    </>
  );
}
