export const parsePassTicketDate = (value) => {
  if (!value) {
    return null;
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
    case "PENDING_PAYMENT":
      return "gold";
    case "COMPLETED":
      return "green";
    case "FAILED":
      return "red";
    default:
      return "default";
  }
};
