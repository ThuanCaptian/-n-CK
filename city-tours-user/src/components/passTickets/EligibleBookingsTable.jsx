import { Button, Table, Tag, Tooltip } from "antd";
import { Link } from "react-router-dom";
import { formatPassTicketDate, formatVnd } from "../../utils/passTicket";

export default function EligibleBookingsTable({
  bookings,
  pagination,
  onChange,
}) {
  const columns = [
    {
      title: "Booking",
      dataIndex: "bookingCode",
      key: "bookingCode",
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
      title: "Điều kiện",
      key: "eligible",
      render: (_, record) =>
        record?.eligible ? (
          <Tag color="green">Có thể pass</Tag>
        ) : (
          <Tooltip title={record?.reason || "Không đủ điều kiện"}>
            <Tag color="red">Không hợp lệ</Tag>
          </Tooltip>
        ),
    },
    {
      title: "Hành động",
      key: "action",
      render: (_, record) => {
        if (record?.eligible) {
          return (
            <Button type="primary" style={{ background: "var(--green-dark)" }}>
              <Link to={`/pass-tickets/create/${record?.bookingId}`}>
                Tạo tin pass
              </Link>
            </Button>
          );
        }

        if (record?.activeListingId) {
          return (
            <Button type="link">
              <Link to={`/pass-tickets/${record?.activeListingId}`}>
                Xem tin đang mở
              </Link>
            </Button>
          );
        }

        return (
          <Tooltip title={record?.reason || "Không đủ điều kiện"}>
            <Button disabled>Không thể tạo</Button>
          </Tooltip>
        );
      },
    },
  ];

  return (
    <Table
      rowKey="bookingId"
      columns={columns}
      dataSource={bookings}
      pagination={{
        current: pagination.page,
        pageSize: pagination.limit,
        total: pagination.total,
      }}
      onChange={(tablePagination) => onChange(tablePagination.current)}
    />
  );
}
