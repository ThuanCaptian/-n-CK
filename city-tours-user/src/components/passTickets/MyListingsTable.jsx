import { Button, Popconfirm, Space, Table, Tag } from "antd";
import { Link } from "react-router-dom";
import {
  formatPassTicketDate,
  formatVnd,
  getPassTicketStatusColor,
  getPassTicketStatusLabel,
} from "../../utils/passTicket";

export default function MyListingsTable({
  listings,
  pagination,
  onChange,
  onCancel,
  isSubmitting,
}) {
  const columns = [
    {
      title: "Code",
      dataIndex: "code",
      key: "code",
    },
    {
      title: "Tour",
      dataIndex: "tourName",
      key: "tourName",
    },
    {
      title: "Khởi hành",
      dataIndex: "startTime",
      key: "startTime",
      render: (value) => formatPassTicketDate(value),
    },
    {
      title: "Giá gốc",
      dataIndex: "originalAmount",
      key: "originalAmount",
      render: (value) => formatVnd(value),
    },
    {
      title: "Giá pass",
      dataIndex: "passAmount",
      key: "passAmount",
      render: (value) => formatVnd(value),
    },
    {
      title: "Trạng thái",
      dataIndex: "status",
      key: "status",
      render: (value) => (
        <Tag color={getPassTicketStatusColor(value)}>
          {getPassTicketStatusLabel(value)}
        </Tag>
      ),
    },
    {
      title: "Hành động",
      key: "action",
      render: (_, record) => (
        <Space>
          <Button type="link">
            <Link to={`/pass-tickets/${record?.id}`}>Chi tiết</Link>
          </Button>

          <Popconfirm
            title="Hủy tin pass vé?"
            okText="Đồng ý"
            cancelText="Không"
            onConfirm={() => onCancel(record?.id)}
            disabled={record?.status !== "LISTED"}
          >
            <Button
              danger
              type="link"
              loading={isSubmitting}
              disabled={record?.status !== "LISTED"}
            >
              Hủy tin
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <Table
      rowKey="id"
      columns={columns}
      dataSource={listings}
      pagination={{
        current: pagination.page,
        pageSize: pagination.limit,
        total: pagination.total,
      }}
      onChange={(tablePagination) => onChange(tablePagination.current)}
    />
  );
}
