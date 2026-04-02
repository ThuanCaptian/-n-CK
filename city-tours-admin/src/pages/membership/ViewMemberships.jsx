import { useEffect, useMemo, useState } from "react";
import {
  Breadcrumb,
  Button,
  Card,
  Col,
  Form,
  Input,
  Modal,
  Row,
  Select,
  Space,
  Statistic,
  Table,
  Tag,
  message,
  Descriptions,
  Progress,
} from "antd";
import { useDispatch, useSelector } from "react-redux";
import CustomText from "../../components/common/CustomText";
import {
  clearMembershipAdminState,
  getAdminMembershipSettings,
  getAdminMembershipUserDetail,
  getMembershipUsers,
  updateAdminMembershipSettings,
  updateAdminMembershipUserOverride,
} from "../../features/membership/MembershipSlice";

const OVERRIDE_OPTIONS = ["AUTO", "FORCE_VIP", "FORCE_STANDARD"];
const PAGE_SIZE_OPTIONS = [5, 10, 20];

const formatCurrency = (value) =>
  new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value || 0);

export default function ViewMemberships() {
  const dispatch = useDispatch();
  const [form] = Form.useForm();
  const users = useSelector((state) => state.membership?.users);
  const settings = useSelector((state) => state.membership?.settings);
  const selectedUserMembership = useSelector(
    (state) => state.membership?.selectedUserMembership
  );
  const isLoading = useSelector((state) => state.membership?.isLoading);
  const isSubmitting = useSelector((state) => state.membership?.isSubmitting);
  const error = useSelector((state) => state.membership?.error);
  const successMessage = useSelector((state) => state.membership?.message);

  const [detailOpen, setDetailOpen] = useState(false);
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [filters, setFilters] = useState({
    search: "",
    role: "",
    status: "",
    vip: "",
    vipSource: "",
    vipOverrideMode: "",
  });

  useEffect(() => {
    dispatch(
      getMembershipUsers({
        page: 1,
        limit: 1000,
        search: "",
        role: "",
        status: "",
      })
    );
    dispatch(getAdminMembershipSettings());
  }, [dispatch]);

  useEffect(() => {
    if (settings) {
      form.setFieldsValue({
        depositPercent: settings?.depositPercent,
        vipMinCompletedTours: settings?.vipMinCompletedTours,
        vipMinCompletedAmount: settings?.vipMinCompletedAmount,
      });
    }
  }, [form, settings]);

  useEffect(() => {
    if (successMessage) {
      message.success(successMessage);
      dispatch(clearMembershipAdminState());
      dispatch(getAdminMembershipSettings());
      dispatch(
        getMembershipUsers({
          page: 1,
          limit: 1000,
          search: "",
          role: "",
          status: "",
        })
      );
    }
  }, [dispatch, successMessage]);

  useEffect(() => {
    if (error) {
      message.error(error);
      dispatch(clearMembershipAdminState());
    }
  }, [dispatch, error]);

  const filteredUsers = useMemo(() => {
    return (users || []).filter((user) => {
      const searchValue = filters.search.trim().toLowerCase();
      const matchesSearch =
        !searchValue ||
        user?.username?.toLowerCase()?.includes(searchValue) ||
        user?.email?.toLowerCase()?.includes(searchValue);
      const matchesRole =
        !filters.role || user?.roles?.includes(filters.role);
      const matchesStatus =
        !filters.status || user?.status === filters.status;
      const matchesVip =
        !filters.vip ||
        String(Boolean(user?.vip)) === filters.vip;
      const matchesVipSource =
        !filters.vipSource || user?.vipSource === filters.vipSource;
      const matchesOverride =
        !filters.vipOverrideMode ||
        user?.vipOverrideMode === filters.vipOverrideMode;

      return (
        matchesSearch &&
        matchesRole &&
        matchesStatus &&
        matchesVip &&
        matchesVipSource &&
        matchesOverride
      );
    });
  }, [filters, users]);

  const paginatedUsers = useMemo(() => {
    const startIndex = (page - 1) * pageSize;
    return filteredUsers.slice(startIndex, startIndex + pageSize);
  }, [filteredUsers, page, pageSize]);

  const statistics = useMemo(() => {
    const vipUsers = filteredUsers.filter((user) => user?.vip);
    return {
      totalUsers: filteredUsers.length,
      vipUsers: vipUsers.length,
      autoVip: vipUsers.filter((user) => user?.vipSource === "AUTO").length,
      manualVip: vipUsers.filter((user) => user?.vipSource === "ADMIN_OVERRIDE")
        .length,
      bookFirstReady: filteredUsers.filter((user) => user?.vip).length,
    };
  }, [filteredUsers]);

  const handleUpdateSettings = async (values) => {
    await dispatch(updateAdminMembershipSettings(values));
  };

  const handleOpenDetail = (userId) => {
    dispatch(getAdminMembershipUserDetail(userId));
    setDetailOpen(true);
  };

  const handleUpdateOverride = async (userId, vipOverrideMode) => {
    await dispatch(
      updateAdminMembershipUserOverride({ userId, vipOverrideMode })
    );
  };

  const columns = [
    {
      title: "Username",
      dataIndex: "username",
    },
    {
      title: "Email",
      dataIndex: "email",
    },
    {
      title: "Role",
      dataIndex: "roles",
      render: (roles) =>
        roles?.map((role) => (
          <Tag key={role} color="blue">
            {role}
          </Tag>
        )),
    },
    {
      title: "VIP",
      dataIndex: "vip",
      render: (vip) => (
        <Tag color={vip ? "gold" : "default"}>{vip ? "VIP" : "STANDARD"}</Tag>
      ),
    },
    {
      title: "Source",
      dataIndex: "vipSource",
      render: (vipSource) => (
        <Tag color={vipSource === "AUTO" ? "blue" : "purple"}>
          {vipSource || "-"}
        </Tag>
      ),
    },
    {
      title: "Override",
      dataIndex: "vipOverrideMode",
      render: (vipOverrideMode, record) => (
        <Select
          value={vipOverrideMode || "AUTO"}
          style={{ width: 150 }}
          onChange={(value) => handleUpdateOverride(record?.id, value)}
          options={OVERRIDE_OPTIONS.map((option) => ({
            label: option,
            value: option,
          }))}
        />
      ),
    },
    {
      title: "Completed tours",
      dataIndex: "totalCompletedTours",
      render: (value) => value || 0,
    },
    {
      title: "Completed amount",
      dataIndex: "totalCompletedAmount",
      render: (value) => formatCurrency(value),
    },
    {
      title: "Action",
      render: (_, record) => (
        <Button onClick={() => handleOpenDetail(record?.id)}>Chi tiết</Button>
      ),
    },
  ];

  return (
    <>
      <Row
        style={{
          padding: "20px",
          background: "var( --white)",
          borderRadius: "8px",
        }}
      >
        <Col span={24}>
          <Breadcrumb
            items={[
              {
                title: (
                  <CustomText
                    size={"18px"}
                    weight={"500"}
                    color={"var(--black-text)"}
                    isButton={true}
                  >
                    Membership Management
                  </CustomText>
                ),
              },
            ]}
          />
        </Col>

        <Col span={24} style={{ marginTop: 20 }}>
          <Row gutter={[16, 16]}>
            <Col xs={24} md={12} xl={6}>
              <Card>
                <Statistic title="Users loaded" value={statistics.totalUsers} />
              </Card>
            </Col>
            <Col xs={24} md={12} xl={6}>
              <Card>
                <Statistic title="VIP users" value={statistics.vipUsers} />
              </Card>
            </Col>
            <Col xs={24} md={12} xl={6}>
              <Card>
                <Statistic title="VIP auto" value={statistics.autoVip} />
              </Card>
            </Col>
            <Col xs={24} md={12} xl={6}>
              <Card>
                <Statistic title="VIP manual" value={statistics.manualVip} />
              </Card>
            </Col>
          </Row>
        </Col>

        <Col span={24} style={{ marginTop: 20 }}>
          <Card title="VIP Settings">
            <Form layout="vertical" form={form} onFinish={handleUpdateSettings}>
              <Row gutter={16}>
                <Col xs={24} md={8}>
                  <Form.Item
                    label="Deposit percent"
                    name="depositPercent"
                    rules={[{ required: true, message: "Required" }]}
                  >
                    <Input type="number" min={1} max={100} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={8}>
                  <Form.Item
                    label="VIP min completed tours"
                    name="vipMinCompletedTours"
                    rules={[{ required: true, message: "Required" }]}
                  >
                    <Input type="number" min={0} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={8}>
                  <Form.Item
                    label="VIP min completed amount"
                    name="vipMinCompletedAmount"
                    rules={[{ required: true, message: "Required" }]}
                  >
                    <Input type="number" min={0} />
                  </Form.Item>
                </Col>
              </Row>

              <Button type="primary" htmlType="submit" loading={isSubmitting}>
                Lưu cấu hình
              </Button>
            </Form>
          </Card>
        </Col>

        <Col span={24} style={{ marginTop: 20 }}>
          <Card title="VIP Users">
            <Row gutter={[12, 12]} style={{ marginBottom: 16 }}>
              <Col xs={24} md={8}>
                <Input.Search
                  placeholder="Search username / email"
                  allowClear
                  onSearch={(value) => {
                    setPage(1);
                    setFilters((prev) => ({ ...prev, search: value }));
                  }}
                />
              </Col>
              <Col xs={12} md={4}>
                <Select
                  style={{ width: "100%" }}
                  value={filters.role}
                  onChange={(value) => {
                    setPage(1);
                    setFilters((prev) => ({ ...prev, role: value }));
                  }}
                  options={[
                    { label: "All roles", value: "" },
                    { label: "Customer", value: "ROLE_CUSTOMER" },
                    { label: "Staff", value: "ROLE_STAFF" },
                    { label: "Admin", value: "ROLE_ADMIN" },
                  ]}
                />
              </Col>
              <Col xs={12} md={4}>
                <Select
                  style={{ width: "100%" }}
                  value={filters.status}
                  onChange={(value) => {
                    setPage(1);
                    setFilters((prev) => ({ ...prev, status: value }));
                  }}
                  options={[
                    { label: "All status", value: "" },
                    { label: "ACTIVE", value: "ACTIVE" },
                    { label: "IN_ACTIVE", value: "IN_ACTIVE" },
                  ]}
                />
              </Col>
              <Col xs={12} md={4}>
                <Select
                  style={{ width: "100%" }}
                  value={filters.vip}
                  onChange={(value) => {
                    setPage(1);
                    setFilters((prev) => ({ ...prev, vip: value }));
                  }}
                  options={[
                    { label: "All VIP", value: "" },
                    { label: "VIP", value: "true" },
                    { label: "Non-VIP", value: "false" },
                  ]}
                />
              </Col>
              <Col xs={12} md={4}>
                <Select
                  style={{ width: "100%" }}
                  value={filters.vipSource}
                  onChange={(value) => {
                    setPage(1);
                    setFilters((prev) => ({ ...prev, vipSource: value }));
                  }}
                  options={[
                    { label: "All source", value: "" },
                    { label: "AUTO", value: "AUTO" },
                    { label: "ADMIN_OVERRIDE", value: "ADMIN_OVERRIDE" },
                  ]}
                />
              </Col>
              <Col xs={12} md={4}>
                <Select
                  style={{ width: "100%" }}
                  value={filters.vipOverrideMode}
                  onChange={(value) => {
                    setPage(1);
                    setFilters((prev) => ({ ...prev, vipOverrideMode: value }));
                  }}
                  options={[
                    { label: "All override", value: "" },
                    ...OVERRIDE_OPTIONS.map((option) => ({
                      label: option,
                      value: option,
                    })),
                  ]}
                />
              </Col>
            </Row>

            <Table
              rowKey="id"
              loading={isLoading}
              columns={columns}
              dataSource={paginatedUsers}
              pagination={{
                current: page,
                pageSize,
                total: filteredUsers.length,
                showSizeChanger: true,
                pageSizeOptions: PAGE_SIZE_OPTIONS.map(String),
                onChange: (nextPage, nextPageSize) => {
                  setPage(nextPage);
                  setPageSize(nextPageSize);
                },
              }}
            />
          </Card>
        </Col>
      </Row>

      <Modal
        title="Membership Detail"
        open={detailOpen}
        footer={null}
        onCancel={() => setDetailOpen(false)}
      >
        {selectedUserMembership ? (
          <Space direction="vertical" size={16} style={{ width: "100%" }}>
            <Descriptions column={1} bordered size="small">
              <Descriptions.Item label="Username">
                {selectedUserMembership?.username}
              </Descriptions.Item>
              <Descriptions.Item label="Customer">
                {selectedUserMembership?.customerName}
              </Descriptions.Item>
              <Descriptions.Item label="VIP">
                <Tag color={selectedUserMembership?.vip ? "gold" : "default"}>
                  {selectedUserMembership?.vip ? "VIP" : "STANDARD"}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="Source">
                {selectedUserMembership?.vipSource}
              </Descriptions.Item>
              <Descriptions.Item label="Override">
                {selectedUserMembership?.vipOverrideMode}
              </Descriptions.Item>
              <Descriptions.Item label="Allowed options">
                {(selectedUserMembership?.allowedPaymentOptions || []).join(", ")}
              </Descriptions.Item>
              <Descriptions.Item label="Completed tours">
                {selectedUserMembership?.totalCompletedTours || 0}
              </Descriptions.Item>
              <Descriptions.Item label="Completed amount">
                {formatCurrency(selectedUserMembership?.totalCompletedAmount)}
              </Descriptions.Item>
              <Descriptions.Item label="Remaining to VIP">
                {selectedUserMembership?.remainingToursToVip || 0} tours,{" "}
                {formatCurrency(selectedUserMembership?.remainingAmountToVip)}
              </Descriptions.Item>
            </Descriptions>

            <div>
              <CustomText
                size={"14px"}
                weight={"500"}
                color={"var(--gray-text)"}
              >
                Tour progress
              </CustomText>
              <Progress
                percent={
                  selectedUserMembership?.vipMinCompletedTours
                    ? Math.min(
                        ((selectedUserMembership?.totalCompletedTours || 0) /
                          selectedUserMembership?.vipMinCompletedTours) *
                          100,
                        100
                      )
                    : 0
                }
              />
            </div>

            <div>
              <CustomText
                size={"14px"}
                weight={"500"}
                color={"var(--gray-text)"}
              >
                Amount progress
              </CustomText>
              <Progress
                percent={
                  selectedUserMembership?.vipMinCompletedAmount
                    ? Math.min(
                        ((selectedUserMembership?.totalCompletedAmount || 0) /
                          selectedUserMembership?.vipMinCompletedAmount) *
                          100,
                        100
                      )
                    : 0
                }
                strokeColor="var(--green-dark)"
              />
            </div>
          </Space>
        ) : null}
      </Modal>
    </>
  );
}
