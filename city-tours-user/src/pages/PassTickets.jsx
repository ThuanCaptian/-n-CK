import { useEffect, useMemo, useState } from "react";
import {
  Button,
  Col,
  DatePicker,
  Empty,
  Input,
  Pagination,
  Row,
  Tabs,
  message,
} from "antd";
import { useDispatch, useSelector } from "react-redux";
import Loading from "../components/common/Loading";
import CustomText from "../components/common/CustomText";
import ListingCard from "../components/passTickets/ListingCard";
import MyListingsTable from "../components/passTickets/MyListingsTable";
import EligibleBookingsTable from "../components/passTickets/EligibleBookingsTable";
import {
  cancelPassTicketListing,
  clearPassTicketState,
  getEligiblePassTicketBookings,
  getMyPassTicketListings,
  getPublicPassTicketListings,
} from "../features/passTickets/PassTicketSlice";

export default function PassTickets() {
  const dispatch = useDispatch();
  const isLoggedIn = useSelector((state) => Boolean(state.auth?.info?.sub));
  const isLoading = useSelector((state) => state.passTickets?.isLoading);
  const isSubmitting = useSelector((state) => state.passTickets?.isSubmitting);
  const publicListings = useSelector((state) => state.passTickets?.publicListings);
  const publicPage = useSelector((state) => state.passTickets?.publicPage);
  const publicLimit = useSelector((state) => state.passTickets?.publicLimit);
  const publicTotals = useSelector((state) => state.passTickets?.publicTotals);
  const myListings = useSelector((state) => state.passTickets?.myListings);
  const myPage = useSelector((state) => state.passTickets?.myPage);
  const myLimit = useSelector((state) => state.passTickets?.myLimit);
  const myTotals = useSelector((state) => state.passTickets?.myTotals);
  const eligibleBookings = useSelector(
    (state) => state.passTickets?.eligibleBookings
  );
  const eligiblePage = useSelector((state) => state.passTickets?.eligiblePage);
  const eligibleLimit = useSelector((state) => state.passTickets?.eligibleLimit);
  const eligibleTotals = useSelector(
    (state) => state.passTickets?.eligibleTotals
  );
  const messageText = useSelector((state) => state.passTickets?.message);
  const error = useSelector((state) => state.passTickets?.error);

  const [publicFilters, setPublicFilters] = useState({
    page: 1,
    limit: 6,
    search: "",
    startDate: "",
  });
  const [myFilters, setMyFilters] = useState({
    page: 1,
    limit: 5,
    status: "",
  });
  const [eligibleFilters, setEligibleFilters] = useState({
    page: 1,
    limit: 5,
    search: "",
  });

  useEffect(() => {
    dispatch(getPublicPassTicketListings(publicFilters));
  }, [dispatch, publicFilters]);

  useEffect(() => {
    if (isLoggedIn) {
      dispatch(getMyPassTicketListings(myFilters));
      dispatch(getEligiblePassTicketBookings(eligibleFilters));
    }
  }, [dispatch, eligibleFilters, isLoggedIn, myFilters]);

  useEffect(() => {
    if (messageText) {
      message.success(messageText);
      dispatch(clearPassTicketState());
    }
  }, [dispatch, messageText]);

  useEffect(() => {
    if (error) {
      message.error(error);
      dispatch(clearPassTicketState());
    }
  }, [dispatch, error]);

  const tabItems = useMemo(() => {
    const baseTabs = [
      {
        key: "marketplace",
        label: "Sàn vé",
        children: (
          <>
            <Row
              gutter={[16, 16]}
              align="middle"
              style={{ marginBottom: "24px" }}
            >
              <Col xs={24} md={12}>
                <Input.Search
                  placeholder="Tìm theo mã booking, tên tour..."
                  onSearch={(value) =>
                    setPublicFilters((prev) => ({
                      ...prev,
                      page: 1,
                      search: value,
                    }))
                  }
                  allowClear
                />
              </Col>
              <Col xs={24} md={8}>
                <DatePicker
                  style={{ width: "100%" }}
                  format="DD/MM/YYYY"
                  onChange={(_, dateString) =>
                    setPublicFilters((prev) => ({
                      ...prev,
                      page: 1,
                      startDate: dateString || "",
                    }))
                  }
                />
              </Col>
              <Col xs={24} md={4}>
                <Button
                  onClick={() =>
                    setPublicFilters({
                      page: 1,
                      limit: 6,
                      search: "",
                      startDate: "",
                    })
                  }
                >
                  Đặt lại
                </Button>
              </Col>
            </Row>

            {publicListings?.length > 0 ? (
              <>
                <Row gutter={[16, 16]}>
                  {publicListings.map((listing) => (
                    <Col xs={24} md={12} xl={8} key={listing?.id}>
                      <ListingCard listing={listing} isLoggedIn={isLoggedIn} />
                    </Col>
                  ))}
                </Row>

                <Row justify="end" style={{ marginTop: "24px" }}>
                  <Pagination
                    current={publicPage}
                    pageSize={publicLimit}
                    total={publicTotals}
                    onChange={(page) =>
                      setPublicFilters((prev) => ({ ...prev, page }))
                    }
                  />
                </Row>
              </>
            ) : (
              <Empty description="Chưa có vé nào đang mở bán" />
            )}
          </>
        ),
      },
    ];

    if (!isLoggedIn) {
      return baseTabs;
    }

    return [
      ...baseTabs,
      {
        key: "myListings",
        label: "Vé của tôi",
        children: (
          <MyListingsTable
            listings={myListings}
            pagination={{ page: myPage, limit: myLimit, total: myTotals }}
            isSubmitting={isSubmitting}
            onChange={(page) => setMyFilters((prev) => ({ ...prev, page }))}
            onCancel={(listingId) => {
              dispatch(cancelPassTicketListing(listingId)).then(() => {
                dispatch(getMyPassTicketListings(myFilters));
                dispatch(getPublicPassTicketListings(publicFilters));
                dispatch(getEligiblePassTicketBookings(eligibleFilters));
              });
            }}
          />
        ),
      },
      {
        key: "eligibleBookings",
        label: "Booking đủ điều kiện",
        children: (
          <EligibleBookingsTable
            bookings={eligibleBookings}
            pagination={{
              page: eligiblePage,
              limit: eligibleLimit,
              total: eligibleTotals,
            }}
            onChange={(page) =>
              setEligibleFilters((prev) => ({ ...prev, page }))
            }
          />
        ),
      },
    ];
  }, [
    dispatch,
    eligibleBookings,
    eligibleFilters,
    eligibleLimit,
    eligiblePage,
    eligibleTotals,
    isLoggedIn,
    isSubmitting,
    myFilters,
    myLimit,
    myListings,
    myPage,
    myTotals,
    publicFilters,
    publicLimit,
    publicListings,
    publicPage,
    publicTotals,
  ]);

  return (
    <>
      {isLoading && <Loading />}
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
          <Col span={24} style={{ marginBottom: "24px" }}>
            <CustomText size={"28px"} weight={"700"} color={"var(--gray-text)"}>
              Khu Vé
            </CustomText>
            <br />
            <CustomText size={"14px"} weight={"400"} color={"var(--gray-text)"}>
              Sàn giao dịch pass vé cận ngày với giá mặc định bằng 70% giá gốc.
            </CustomText>
          </Col>

          <Col span={24}>
            <Tabs defaultActiveKey="marketplace" items={tabItems} />
          </Col>
        </Row>
      </Row>
    </>
  );
}
