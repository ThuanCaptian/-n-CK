import { Alert, Button, Card, Col, Form, Input, Row, Statistic } from "antd";
import CustomText from "../common/CustomText";
import {
  formatPassTicketDate,
  formatVnd,
  getRemainingMs,
} from "../../utils/passTicket";

export default function CreateListingForm({
  booking,
  onFinish,
  isSubmitting,
}) {
  const [form] = Form.useForm();

  return (
    <Card bordered={false} style={{ borderRadius: "12px" }}>
      <Row gutter={[16, 16]}>
        <Col span={24}>
          <CustomText size={"24px"} weight={"700"} color={"var(--gray-text)"}>
            Tạo tin pass vé
          </CustomText>
        </Col>

        <Col span={24}>
          {booking?.eligible ? (
            <Alert
              type="success"
              showIcon
              message="Booking hợp lệ để đăng bán"
              description="Hệ thống sẽ giữ nguyên booking gốc và tạo listing pass vé giá 70%."
            />
          ) : (
            <Alert
              type="error"
              showIcon
              message="Booking không đủ điều kiện"
              description={booking?.reason || "Không thể tạo listing."}
            />
          )}
        </Col>

        <Col span={12}>
          <Card size="small">
            <CustomText size={"14px"} weight={"600"} color={"var(--gray-text)"}>
              Tour
            </CustomText>
            <br />
            <CustomText size={"18px"} weight={"700"} color={"var(--gray-text)"}>
              {booking?.tourName}
            </CustomText>
          </Card>
        </Col>

        <Col span={12}>
          <Card size="small">
            <CustomText size={"14px"} weight={"600"} color={"var(--gray-text)"}>
              Ma booking
            </CustomText>
            <br />
            <CustomText size={"18px"} weight={"700"} color={"var(--gray-text)"}>
              {booking?.bookingCode}
            </CustomText>
          </Card>
        </Col>

        <Col span={8}>
          <Card size="small">
            <CustomText size={"13px"} weight={"500"} color={"var(--gray-text)"}>
              Khởi hành
            </CustomText>
            <br />
            <CustomText size={"15px"} weight={"600"} color={"var(--gray-text)"}>
              {formatPassTicketDate(booking?.startTime)}
            </CustomText>
          </Card>
        </Col>

        <Col span={8}>
          <Card size="small">
            <CustomText size={"13px"} weight={"500"} color={"var(--gray-text)"}>
              Giá gốc
            </CustomText>
            <br />
            <CustomText size={"18px"} weight={"700"} color={"var(--gray-text)"}>
              {formatVnd(booking?.originalAmount)}
            </CustomText>
          </Card>
        </Col>

        <Col span={8}>
          <Card size="small">
            <CustomText size={"13px"} weight={"500"} color={"var(--gray-text)"}>
              Giá pass 70%
            </CustomText>
            <br />
            <CustomText size={"18px"} weight={"700"} color={"var(--pink)"}>
              {formatVnd(booking?.passAmount)}
            </CustomText>
          </Card>
        </Col>

        <Col span={24}>
          <Card size="small">
            <Statistic.Countdown
              title="Thời gian còn lại để pass"
              value={Date.now() + getRemainingMs(booking?.startTime)}
              format="D[d] HH[h] mm[m] ss[s]"
              valueStyle={{ color: "var(--green-dark)" }}
            />
          </Card>
        </Col>

        <Col span={24}>
          <Form
            form={form}
            layout="vertical"
            onFinish={onFinish}
            initialValues={{ note: "" }}
          >
            <Form.Item
              label="Ghi chú listing"
              name="note"
              extra="Có thể bỏ trống. Thông tin này sẽ hiện ở trang chi tiết."
            >
              <Input.TextArea rows={4} placeholder="Mô tả ngắn cho người mua" />
            </Form.Item>

            <Button
              htmlType="submit"
              type="primary"
              size="large"
              loading={isSubmitting}
              disabled={!booking?.eligible}
              style={{
                background: "var(--green-dark)",
                borderColor: "var(--green-dark)",
              }}
            >
              Tạo listing pass vé
            </Button>
          </Form>
        </Col>
      </Row>
    </Card>
  );
}
