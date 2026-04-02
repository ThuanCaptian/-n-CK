import { useEffect, useMemo, useState } from "react";
import {
  Breadcrumb,
  Button,
  Card,
  Col,
  DatePicker,
  Descriptions,
  Input,
  Modal,
  Row,
  Select,
  Space,
  Statistic,
  Table,
  Tabs,
  Tag,
  message,
} from "antd";
import { useDispatch, useSelector } from "react-redux";
import CustomText from "../../components/common/CustomText";
import Loading from "../../components/common/Loading";
import {
  clearPassTicketAdminState,
  getAdminPassTicketListingById,
  getAdminPassTicketListings,
  getAdminPassTicketOrders,
  getAdminPassTicketStatistics,
  updateAdminPassTicketListingStatus,
  updateAdminPassTicketOrderStatus,
} from "../../features/passTickets/PassTicketSlice";
import {
  formatPassTicketDate,
  formatVnd,
  getPassTicketStatusColor,
} from "../../utils/passTicket";

const LISTING_STATUS_OPTIONS = ["LISTED", "HIDDEN", "CANCELLED", "EXPIRED"];
const ORDER_STATUS_OPTIONS = [
  "COMPLETED",
  "FAILED",
  "CANCELLED",
  "EXPIRED",
];

export default function ViewPassTickets() {
  const dispatch = useDispatch();
  const isLoading = useSelector((state) => state.passTickets?.isLoading);
  const isSubmitting = useSelector((state) => state.passTickets?.isSubmitting);
  const listings = useSelector((state) => state.passTickets?.listings);
  const listingPage = useSelector((state) => state.passTickets?.listingPage);
  const listingLimit = useSelector((state) => state.passTickets?.listingLimit);
  const listingTotals = useSelector((state) => state.passTickets?.listingTotals);
  const selectedListing = useSelector(
    (state) => state.passTickets?.selectedListing
  );
  const orders = useSelector((state) => state.passTickets?.orders);
  const orderPage = useSelector((state) => state.passTickets?.orderPage);
  const orderLimit = useSelector((state) => state.passTickets?.orderLimit);
  const orderTotals = useSelector((state) => state.passTickets?.orderTotals);
  const statistics = useSelector((state) => state.passTickets?.statistics);
  const messageText = useSelector((state) => state.passTickets?.message);
  const error = useSelector((state) => state.passTickets?.error);

  const [activeTab, setActiveTab] = useState("listings");
  const [detailOpen, setDetailOpen] = useState(false);
  const [listingFilters, setListingFilters] = useState({
    page: 1,
    limit: 5,
    search: "",
    status: "",
    seller: "",
    buyer: "",
    startDate: "",
  });
  const [orderFilters, setOrderFilters] = useState({
    page: 1,
    limit: 5,
    status: "",
    seller: "",
    buyer: "",
    listingId: "",
  });

  useEffect(() => {
    dispatch(getAdminPassTicketListings(listingFilters));
  }, [dispatch, listingFilters]);

  useEffect(() => {
    dispatch(getAdminPassTicketOrders(orderFilters));
  }, [dispatch, orderFilters]);

  useEffect(() => {
    dispatch(getAdminPassTicketStatistics());
  }, [dispatch]);

  useEffect(() => {
    if (messageText) {
      message.success(messageText);
      dispatch(clearPassTicketAdminState());
      dispatch(getAdminPassTicketListings(listingFilters));
      dispatch(getAdminPassTicketOrders(orderFilters));
      dispatch(getAdminPassTicketStatistics());
    }
  }, [dispatch, listingFilters, messageText, orderFilters]);

  useEffect(() => {
    if (error) {
      message.error(error);
      dispatch(clearPassTicketAdminState());
    }
  }, [dispatch, error]);

  const handleOpenDetail = (listingId) => {
    dispatch(getAdminPassTicketListingById(listingId));
    setDetailOpen(true);
  };

  const handleUpdateListingStatus = (listingId, status) => {
    dispatch(updateAdminPassTicketListingStatus({ listingId, status }));
  };

  const handleUpdateOrderStatus = (orderId, status) => {
    dispatch(updateAdminPassTicketOrderStatus({ orderId, status }));
  };

  const listingColumns = useMemo(
    () => [
      {
        title: "Code",
        dataIndex: "code",
      },
      {
        title: "Tour",
        dataIndex: "tourName",
      },
      {
        title: "Nguoi ban",
        dataIndex: "sellerName",
      },
      {
        title: "Nguoi mua",
        dataIndex: "buyerName",
        render: (value) => value || "-",
      },
      {
        title: "Khoi hanh",
        dataIndex: "startTime",
        render: (value) => formatPassTicketDate(value),
      },
      {
        title: "Gia pass",
        dataIndex: "passAmount",
        render: (value) => formatVnd(value),
      },
      {
        title: "Trang thai",
        dataIndex: "status",
        render: (value) => <Tag color={getPassTicketStatusColor(value)}>{value}</Tag>,
      },
      {
        title: "Hanh dong",
        render: (_, record) => {
          const availableStatuses =
            record?.status === "SOLD"
              ? []
              : LISTING_STATUS_OPTIONS.filter((status) => status !== record?.status);

          return (
            <Space direction="vertical" size="small">
              <Space>
                <Button onClick={() => handleOpenDetail(record?.id)}>
                  Chi tiet
                </Button>
                <Button
                  onClick={() => {
                    setActiveTab("orders");
                    setOrderFilters((prev) => ({
                      ...prev,
                      page: 1,
                      listingId: record?.id,
                    }));
                  }}
                >
                  Lich su GD
                </Button>
              </Space>

              {availableStatuses.length > 0 ? (
                <Select
                  placeholder="Cap nhat status"
                  style={{ width: 150 }}
                  onChange={(value) =>
                    handleUpdateListingStatus(record?.id, value)
                  }
                  value={undefined}
                >
                  {availableStatuses.map((status) => (
                    <Select.Option key={status} value={status}>
                      {status}
                    </Select.Option>
                  ))}
                </Select>
              ) : (
                <Tag color="blue">Khong the doi</Tag>
              )}
            </Space>
          );
        },
      },
    ],
    []
  );

  const orderColumns = useMemo(
    () => [
      {
        title: "Code",
        dataIndex: "code",
      },
      {
        title: "Listing",
        dataIndex: "listingCode",
      },
      {
        title: "Nguoi ban",
        dataIndex: "sellerName",
      },
      {
        title: "Nguoi mua",
        dataIndex: "buyerName",
      },
      {
        title: "Gia pass",
        dataIndex: "passAmount",
        render: (value) => formatVnd(value),
      },
      {
        title: "Order status",
        dataIndex: "orderStatus",
        render: (value) => <Tag color={getPassTicketStatusColor(value)}>{value}</Tag>,
      },
      {
        title: "Payment",
        dataIndex: "paymentStatus",
        render: (value) => <Tag color={getPassTicketStatusColor(value)}>{value}</Tag>,
      },
      {
        title: "Pay date",
        dataIndex: "payDate",
        render: (value) => value || "-",
      },
      {
        title: "Cap nhat",
        render: (_, record) => {
          const availableStatuses =
            record?.orderStatus === "COMPLETED"
              ? []
              : ORDER_STATUS_OPTIONS.filter(
                  (status) => status !== record?.orderStatus
                );

          return availableStatuses.length > 0 ? (
            <Select
              placeholder="Cap nhat status"
              style={{ width: 160 }}
              onChange={(value) => handleUpdateOrderStatus(record?.id, value)}
              value={undefined}
            >
              {availableStatuses.map((status) => (
                <Select.Option key={status} value={status}>
                  {status}
                </Select.Option>
              ))}
            </Select>
          ) : (
            <Tag color="blue">Khong the doi</Tag>
          );
        },
      },
    ],
    []
  );

  const tabItems = [
    {
      key: "listings",
      label: "Listings",
      children: (
        <>
          <Row gutter={[12, 12]} style={{ marginBottom: "16px" }}>
            <Col xs={24} md={8}>
              <Input.Search
                placeholder="Search code / tour / booking"
                onSearch={(value) =>
                  setListingFilters((prev) => ({
                    ...prev,
                    page: 1,
                    search: value,
                  }))
                }
              />
            </Col>
            <Col xs={12} md={4}>
              <Select
                value={listingFilters.status}
                onChange={(value) =>
                  setListingFilters((prev) => ({
                    ...prev,
                    page: 1,
                    status: value,
                  }))
                }
                style={{ width: "100%" }}
                options={[
                  { label: "All status", value: "" },
                  ...LISTING_STATUS_OPTIONS.map((status) => ({
                    label: status,
                    value: status,
                  })),
                  { label: "SOLD", value: "SOLD" },
                  { label: "RESERVED", value: "RESERVED" },
                ]}
              />
            </Col>
            <Col xs={12} md={4}>
              <Input
                placeholder="Seller"
                value={listingFilters.seller}
                onChange={(event) =>
                  setListingFilters((prev) => ({
                    ...prev,
                    page: 1,
                    seller: event.target.value,
                  }))
                }
              />
            </Col>
            <Col xs={12} md={4}>
              <Input
                placeholder="Buyer"
                value={listingFilters.buyer}
                onChange={(event) =>
                  setListingFilters((prev) => ({
                    ...prev,
                    page: 1,
                    buyer: event.target.value,
                  }))
                }
              />
            </Col>
            <Col xs={12} md={4}>
              <DatePicker
                style={{ width: "100%" }}
                format="DD/MM/YYYY"
                onChange={(_, dateString) =>
                  setListingFilters((prev) => ({
                    ...prev,
                    page: 1,
                    startDate: dateString || "",
                  }))
                }
              />
            </Col>
          </Row>

          <Table
            rowKey="id"
            columns={listingColumns}
            dataSource={listings}
            pagination={{
              current: listingPage,
              pageSize: listingLimit,
              total: listingTotals,
            }}
            onChange={(pagination) =>
              setListingFilters((prev) => ({
                ...prev,
                page: pagination.current,
                limit: pagination.pageSize,
              }))
            }
          />
        </>
      ),
    },
    {
      key: "orders",
      label: "Orders",
      children: (
        <>
          <Row gutter={[12, 12]} style={{ marginBottom: "16px" }}>
            <Col xs={24} md={6}>
              <Select
                value={orderFilters.status}
                onChange={(value) =>
                  setOrderFilters((prev) => ({
                    ...prev,
                    page: 1,
                    status: value,
                  }))
                }
                style={{ width: "100%" }}
                options={[
                  { label: "All status", value: "" },
                  ...ORDER_STATUS_OPTIONS.map((status) => ({
                    label: status,
                    value: status,
                  })),
                  { label: "PENDING_PAYMENT", value: "PENDING_PAYMENT" },
                ]}
              />
            </Col>
            <Col xs={24} md={6}>
              <Input
                placeholder="Seller"
                value={orderFilters.seller}
                onChange={(event) =>
                  setOrderFilters((prev) => ({
                    ...prev,
                    page: 1,
                    seller: event.target.value,
                  }))
                }
              />
            </Col>
            <Col xs={24} md={6}>
              <Input
                placeholder="Buyer"
                value={orderFilters.buyer}
                onChange={(event) =>
                  setOrderFilters((prev) => ({
                    ...prev,
                    page: 1,
                    buyer: event.target.value,
                  }))
                }
              />
            </Col>
            <Col xs={24} md={6}>
              <Input
                placeholder="Listing ID"
                value={orderFilters.listingId}
                onChange={(event) =>
                  setOrderFilters((prev) => ({
                    ...prev,
                    page: 1,
                    listingId: event.target.value,
                  }))
                }
              />
            </Col>
          </Row>

          <Table
            rowKey="id"
            columns={orderColumns}
            dataSource={orders}
            pagination={{
              current: orderPage,
              pageSize: orderLimit,
              total: orderTotals,
            }}
            onChange={(pagination) =>
              setOrderFilters((prev) => ({
                ...prev,
                page: pagination.current,
                limit: pagination.pageSize,
              }))
            }
          />
        </>
      ),
    },
  ];

  return (
    <>
      {isLoading && <Loading />}

      <Row
        style={{
          padding: "20px",
          background: "var(--white)",
          borderRadius: "8px",
        }}
      >
        <Col span={24} style={{ marginBottom: "24px" }}>
          <Breadcrumb
            items={[
              {
                title: (
                  <CustomText
                    size={"20px"}
                    weight={"600"}
                    color={"var(--black-text)"}
                    isButton={true}
                  >
                    Pass Ticket Management
                  </CustomText>
                ),
              },
            ]}
          />
        </Col>

        <Col span={24} style={{ marginBottom: "24px" }}>
          <Row gutter={[16, 16]}>
            <Col xs={24} md={8} xl={4}>
              <Card>
                <Statistic
                  title="Tong listing"
                  value={statistics?.totalListings || 0}
                />
              </Card>
            </Col>
            <Col xs={24} md={8} xl={4}>
              <Card>
                <Statistic
                  title="Dang mo ban"
                  value={statistics?.listedListings || 0}
                />
              </Card>
            </Col>
            <Col xs={24} md={8} xl={4}>
              <Card>
                <Statistic
                  title="Da ban"
                  value={statistics?.soldListings || 0}
                />
              </Card>
            </Col>
            <Col xs={24} md={8} xl={4}>
              <Card>
                <Statistic
                  title="Da an"
                  value={statistics?.hiddenListings || 0}
                />
              </Card>
            </Col>
            <Col xs={24} md={8} xl={4}>
              <Card>
                <Statistic
                  title="Order thanh cong"
                  value={statistics?.completedOrders || 0}
                />
              </Card>
            </Col>
            <Col xs={24} md={8} xl={4}>
              <Card>
                <Statistic
                  title="Doanh thu"
                  value={statistics?.revenue || 0}
                  formatter={(value) => formatVnd(value)}
                />
              </Card>
            </Col>
          </Row>
        </Col>

        <Col span={24}>
          <Tabs
            activeKey={activeTab}
            onChange={setActiveTab}
            items={tabItems}
          />
        </Col>
      </Row>

      <Modal
        open={detailOpen}
        onCancel={() => setDetailOpen(false)}
        footer={null}
        title="Chi tiet listing"
        width={720}
      >
        <Descriptions bordered column={1}>
          <Descriptions.Item label="Code">
            {selectedListing?.code}
          </Descriptions.Item>
          <Descriptions.Item label="Booking">
            {selectedListing?.bookingCode}
          </Descriptions.Item>
          <Descriptions.Item label="Tour">
            {selectedListing?.tourName}
          </Descriptions.Item>
          <Descriptions.Item label="Seller">
            {selectedListing?.sellerName}
          </Descriptions.Item>
          <Descriptions.Item label="Buyer">
            {selectedListing?.buyerName || "-"}
          </Descriptions.Item>
          <Descriptions.Item label="Khoi hanh">
            {formatPassTicketDate(selectedListing?.startTime)}
          </Descriptions.Item>
          <Descriptions.Item label="Gia goc">
            {formatVnd(selectedListing?.originalAmount)}
          </Descriptions.Item>
          <Descriptions.Item label="Gia pass">
            {formatVnd(selectedListing?.passAmount)}
          </Descriptions.Item>
          <Descriptions.Item label="Trang thai">
            <Tag color={getPassTicketStatusColor(selectedListing?.status)}>
              {selectedListing?.status}
            </Tag>
          </Descriptions.Item>
          <Descriptions.Item label="Note">
            {selectedListing?.note || "-"}
          </Descriptions.Item>
          <Descriptions.Item label="Updated">
            {selectedListing?.updatedAt
              ? formatPassTicketDate(selectedListing?.updatedAt)
              : "-"}
          </Descriptions.Item>
        </Descriptions>
      </Modal>
    </>
  );
}
