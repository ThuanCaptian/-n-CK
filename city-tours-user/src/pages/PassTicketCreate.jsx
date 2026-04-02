import { useEffect, useMemo } from "react";
import { Alert, Col, Row, message } from "antd";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate, useParams } from "react-router-dom";
import Loading from "../components/common/Loading";
import CreateListingForm from "../components/passTickets/CreateListingForm";
import {
  clearPassTicketState,
  createPassTicketListing,
  getEligiblePassTicketBookings,
} from "../features/passTickets/PassTicketSlice";

export default function PassTicketCreate() {
  const { bookingId } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const isLoggedIn = useSelector((state) => Boolean(state.auth?.info?.sub));
  const eligibleBookings = useSelector(
    (state) => state.passTickets?.eligibleBookings
  );
  const isLoading = useSelector((state) => state.passTickets?.isLoading);
  const isSubmitting = useSelector((state) => state.passTickets?.isSubmitting);
  const messageText = useSelector((state) => state.passTickets?.message);
  const error = useSelector((state) => state.passTickets?.error);

  useEffect(() => {
    if (!isLoggedIn) {
      navigate("/login");
      return;
    }

    dispatch(getEligiblePassTicketBookings({ page: 1, limit: 1000, search: "" }));
  }, [dispatch, isLoggedIn, navigate]);

  useEffect(() => {
    if (messageText) {
      message.success(messageText);
      dispatch(clearPassTicketState());
      navigate("/pass-tickets");
    }
  }, [dispatch, messageText, navigate]);

  useEffect(() => {
    if (error) {
      message.error(error);
      dispatch(clearPassTicketState());
    }
  }, [dispatch, error]);

  const selectedBooking = useMemo(
    () =>
      eligibleBookings?.find(
        (booking) => String(booking?.bookingId) === String(bookingId)
      ),
    [bookingId, eligibleBookings]
  );

  const handleCreateListing = (values) => {
    dispatch(
      createPassTicketListing({
        tourBookingId: Number(bookingId),
        note: values.note || "",
      })
    );
  };

  if (isLoading && !selectedBooking) {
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
          <Col span={24}>
            {selectedBooking ? (
              <CreateListingForm
                booking={selectedBooking}
                onFinish={handleCreateListing}
                isSubmitting={isSubmitting}
              />
            ) : (
              <Alert
                type="warning"
                showIcon
                message="Không tìm thấy booking hợp lệ"
                description="Booking này không tồn tại hoặc không đủ điều kiện để pass vé."
              />
            )}
          </Col>
        </Row>
      </Row>
    </>
  );
}
