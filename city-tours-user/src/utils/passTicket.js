export const parsePassTicketDate = (value) => {
  if (!value) {
    return null;
  }

  if (value instanceof Date) {
    return Number.isNaN(value.getTime()) ? null : value;
  }

  const text = String(value).trim();
  const match = text.match(
    /^(\d{1,2}):(\d{2}):(\d{2})\s*-\s*(\d{1,2})\/(\d{1,2})\/(\d{4})$/
  );

  if (match) {
    const [, hour, minute, second, day, month, year] = match;
    const parsedDate = new Date(
      Number(year),
      Number(month) - 1,
      Number(day),
      Number(hour),
      Number(minute),
      Number(second)
    );

    return Number.isNaN(parsedDate.getTime()) ? null : parsedDate;
  }

  const parsedDate = new Date(text);
  return Number.isNaN(parsedDate.getTime()) ? null : parsedDate;
};

export const formatPassTicketDate = (value) => {
  const parsedDate = parsePassTicketDate(value);

  if (!parsedDate) {
    return "";
  }

  return parsedDate.toLocaleString("vi-VN");
};

export const formatVnd = (amount) =>
  new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(amount || 0);

export const getPassTicketStatusColor = (status) => {
  switch (status) {
    case "LISTED":
      return "green";
    case "RESERVED":
      return "gold";
    case "SOLD":
      return "blue";
    case "CANCELLED":
      return "red";
    case "EXPIRED":
      return "volcano";
    case "HIDDEN":
      return "default";
    case "COMPLETED":
      return "green";
    case "PENDING_PAYMENT":
      return "gold";
    case "FAILED":
      return "red";
    case "PENDING":
      return "gold";
    case "SUCCESS":
      return "green";
    default:
      return "default";
  }
};

export const getPassTicketStatusLabel = (status) => {
  switch (status) {
    case "LISTED":
      return "Đang bán";
    case "RESERVED":
      return "Đang giữ chỗ";
    case "SOLD":
      return "Đã bán";
    case "CANCELLED":
      return "Đã hủy";
    case "EXPIRED":
      return "Hết hạn";
    case "HIDDEN":
      return "Đã ẩn";
    case "PENDING_PAYMENT":
      return "Chờ thanh toán";
    case "COMPLETED":
      return "Hoàn thành";
    case "FAILED":
      return "Thất bại";
    case "SUCCESS":
      return "Thành công";
    default:
      return status || "Không xác định";
  }
};

export const getRemainingMs = (value) => {
  const parsedDate = parsePassTicketDate(value);

  if (!parsedDate) {
    return 0;
  }

  return Math.max(parsedDate.getTime() - Date.now(), 0);
};
