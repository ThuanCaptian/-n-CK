import { Button, Card, Col, Row, Statistic, Tag } from "antd";
import { Link } from "react-router-dom";
import CustomText from "../common/CustomText";
import PassTicketCoverImage from "./PassTicketCoverImage";
import {
  formatPassTicketDate,
  formatVnd,
  getPassTicketStatusColor,
  getPassTicketStatusLabel,
  getRemainingMs,
} from "../../utils/passTicket";

export default function ListingCard({ listing, isLoggedIn }) {
  const countdownValue = Date.now() + getRemainingMs(listing?.startTime);

  return (
    <Card
      bodyStyle={{ padding: "16px" }}
      style={{
        height: "100%",
        borderRadius: "12px",
      }}
    >
      <Row gutter={[16, 16]}>
        <Col span={24}>
          <PassTicketCoverImage
            src={listing?.thumbnail}
            alt={listing?.tourName}
            height={220}
            borderRadius={10}
          />
        </Col>

        <Col span={24}>
          <Row
            justify="space-between"
            align="middle"
            style={{ marginBottom: "12px" }}
          >
            <CustomText size={"18px"} weight={"700"} color={"var(--gray-text)"}>
              {listing?.tourName}
            </CustomText>
            <Tag color={getPassTicketStatusColor(listing?.status)}>
              {getPassTicketStatusLabel(listing?.status)}
            </Tag>
          </Row>

          <Row style={{ marginBottom: "8px" }}>
            <CustomText size={"13px"} weight={"500"} color={"var(--gray-text)"}>
              Booking:
            </CustomText>
            <CustomText
              size={"13px"}
              weight={"400"}
              color={"var(--gray-text)"}
            >
              {" "}
              {listing?.bookingCode}
            </CustomText>
          </Row>

          <Row style={{ marginBottom: "8px" }}>
            <CustomText size={"13px"} weight={"500"} color={"var(--gray-text)"}>
              Khởi hành:
            </CustomText>
            <CustomText
              size={"13px"}
              weight={"400"}
              color={"var(--gray-text)"}
            >
              {" "}
              {formatPassTicketDate(listing?.startTime)}
            </CustomText>
          </Row>

          <Row style={{ marginBottom: "8px" }}>
            <CustomText size={"13px"} weight={"500"} color={"var(--gray-text)"}>
              Người đi:
            </CustomText>
            <CustomText
              size={"13px"}
              weight={"400"}
              color={"var(--gray-text)"}
            >
              {" "}
              {listing?.adults || 0} người lớn, {listing?.children || 0} trẻ em,{" "}
              {listing?.baby || 0} em bé
            </CustomText>
          </Row>

          <Row justify="space-between" style={{ marginTop: "16px" }}>
            <Col>
              <CustomText
                size={"13px"}
                weight={"500"}
                color={"var(--gray-text)"}
                isStrikethrough={true}
              >
                {formatVnd(listing?.originalAmount)}
              </CustomText>
              <br />
              <CustomText size={"22px"} weight={"700"} color={"var(--pink)"}>
                {formatVnd(listing?.passAmount)}
              </CustomText>
            </Col>
            <Col>
              <Statistic.Countdown
                title="Còn lại"
                value={countdownValue}
                valueStyle={{ fontSize: "18px", color: "var(--green-dark)" }}
                format="D[d] HH[h] mm[m]"
              />
            </Col>
          </Row>
        </Col>

        <Col span={24}>
          <Button
            type="primary"
            style={{
              width: "100%",
              background: "var(--green-dark)",
              borderColor: "var(--green-dark)",
            }}
          >
            <Link to={`/pass-tickets/${listing?.id}`}>
              <span style={{ color: "white" }}>
                {isLoggedIn ? "Xem chi tiết và mua" : "Xem chi tiết"}
              </span>
            </Link>
          </Button>
        </Col>
      </Row>
    </Card>
  );
}
