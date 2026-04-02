import { useEffect, useRef, useState } from "react";
import {
  Alert,
  Button,
  Form,
  Image,
  Input,
  Modal,
  Space,
  Tag,
  notification,
} from "antd";
import tourApi from "../../services/tour/TourApi";

const DEFAULT_HCMC_360_URL =
  "https://map3d.visithcmc.vn/?startscene=scene_ben_bach_dang_ban_ngay_(1)&startactions=lookat(15.17,0,104.83,0,0);";
const DEFAULT_SAMPLE_PANORAMA_IMAGE_URL =
  "https://pannellum.org/images/alma.jpg";
const MAX_PANORAMA_SIZE_BYTES = 20 * 1024 * 1024;
const MIN_PANORAMA_RATIO = 1.8;
const MAX_PANORAMA_RATIO = 2.2;
const IMAGE_URL_REGEX = /\.(jpg|jpeg|png|webp|gif|bmp|svg|avif)(\?|#|$)/i;

const isExternalPanoramaLink = (url) => {
  if (!url) {
    return false;
  }

  try {
    new URL(url);
    return !IMAGE_URL_REGEX.test(url);
  } catch (error) {
    return false;
  }
};

const validatePanoramaFile = (file) =>
  new Promise((resolve, reject) => {
    if (!file) {
      reject(new Error("Vui lòng chọn ảnh 360 độ."));
      return;
    }

    if (!file.type?.startsWith("image/")) {
      reject(new Error("Chỉ chấp nhận tệp hình ảnh."));
      return;
    }

    if (file.size > MAX_PANORAMA_SIZE_BYTES) {
      reject(new Error("Ảnh 360 độ phải nhỏ hơn hoặc bằng 20MB."));
      return;
    }

    const objectUrl = URL.createObjectURL(file);
    const image = new window.Image();

    image.onload = () => {
      const ratio = image.width / image.height;
      URL.revokeObjectURL(objectUrl);

      if (ratio < MIN_PANORAMA_RATIO || ratio > MAX_PANORAMA_RATIO) {
        reject(new Error("Ảnh 360 độ nên có tỷ lệ panorama gần 2:1."));
        return;
      }

      resolve();
    };

    image.onerror = () => {
      URL.revokeObjectURL(objectUrl);
      reject(new Error("Không thể đọc ảnh 360 độ."));
    };

    image.src = objectUrl;
  });

export default function TourPanoramaManagerModal({
  open,
  tour,
  loading,
  onClose,
  onTourChanged,
}) {
  const fileInputRef = useRef(null);
  const [panorama360Url, setPanorama360Url] = useState("");
  const [isUploading, setIsUploading] = useState(false);
  const [isRemoving, setIsRemoving] = useState(false);
  const [isSavingLink, setIsSavingLink] = useState(false);
  const [isPreviewOpen, setIsPreviewOpen] = useState(false);

  useEffect(() => {
    setPanorama360Url(tour?.panorama360Url || "");
  }, [tour]);

  const isExternalLink = isExternalPanoramaLink(panorama360Url);

  const resetFileInput = () => {
    if (fileInputRef.current) {
      fileInputRef.current.value = "";
    }
  };

  const persistPanoramaUrl = async (nextUrl) => {
    const response = await tourApi.updateTourPanorama360(tour.id, nextUrl);

    if (response?.data?.id) {
      setPanorama360Url(response.data.panorama360Url || "");
      onTourChanged?.(response.data);
      return response.data;
    }

    throw new Error(
      response?.error?.data?.message || "Không thể lưu nội dung 360."
    );
  };

  const handleSelectFile = async (event) => {
    const file = event.target.files?.[0];

    if (!file || !tour?.id) {
      return;
    }

    try {
      await validatePanoramaFile(file);
      setIsUploading(true);

      const uploadResponse = await tourApi.uploadTourPanorama360(file);
      const uploadedUrl = uploadResponse?.data?.panorama360Url;

      if (!uploadedUrl) {
        throw new Error(
          uploadResponse?.error?.data?.message || "Không thể tải ảnh 360 độ."
        );
      }

      await persistPanoramaUrl(uploadedUrl);

      notification.success({
        message: "Cập nhật ảnh 360 thành công",
        description: "Tour đã được gắn ảnh tham quan 360 độ.",
      });
    } catch (error) {
      notification.error({
        message: "Không thể cập nhật ảnh 360",
        description: error?.message || "Đã xảy ra lỗi khi xử lý ảnh 360.",
      });
      resetFileInput();
    } finally {
      setIsUploading(false);
    }
  };

  const handleSaveLink = async (nextUrl) => {
    if (!tour?.id || !nextUrl) {
      notification.warning({
        message: "Thiếu link 360",
        description: "Vui lòng nhập link 360 trước khi lưu.",
      });
      return;
    }

    try {
      setIsSavingLink(true);
      await persistPanoramaUrl(nextUrl);
      notification.success({
        message: "Lưu link 360 thành công",
        description: "Tour đã được gắn link 360 ngoài hệ thống.",
      });
    } catch (error) {
      notification.error({
        message: "Không thể lưu link 360",
        description: error?.message || "Đã xảy ra lỗi khi lưu link 360.",
      });
    } finally {
      setIsSavingLink(false);
    }
  };

  const handleRemovePanorama = async () => {
    if (!tour?.id || !panorama360Url) {
      return;
    }

    try {
      setIsRemoving(true);

      const response = await tourApi.removeTourPanorama360(tour.id);

      if (response?.data?.id) {
        setPanorama360Url("");
        onTourChanged?.(response.data);
        resetFileInput();
        notification.success({
          message: "Đã xóa nội dung 360",
          description: "Nội dung 360 đã được gỡ khỏi tour.",
        });
      } else {
        throw new Error(
          response?.error?.data?.message || "Không thể xóa nội dung 360."
        );
      }
    } catch (error) {
      notification.error({
        message: "Không thể xóa nội dung 360",
        description: error?.message || "Đã xảy ra lỗi khi xóa nội dung 360.",
      });
    } finally {
      setIsRemoving(false);
    }
  };

  const handleOpenPreview = () => {
    if (!panorama360Url) {
      return;
    }

    if (isExternalLink) {
      window.open(panorama360Url, "_blank", "noopener,noreferrer");
      return;
    }

    setIsPreviewOpen(true);
  };

  return (
    <>
      <Modal
        open={open}
        onCancel={onClose}
        footer={null}
        title={tour ? `Quản lý ảnh 360: ${tour.name}` : "Quản lý ảnh 360"}
        width={1000}
        centered
      >
        {loading ? (
          <div style={{ padding: "40px 0", textAlign: "center" }}>
            Đang tải thông tin tour...
          </div>
        ) : (
          <Space direction="vertical" size={16} style={{ width: "100%" }}>
            <Alert
              type="info"
              showIcon
              message="Có thể dùng ảnh panorama hoặc link 360 ngoài hệ thống"
              description="Link như map3d.visithcmc.vn sẽ được mở ở tab mới vì website đó chặn nhúng iframe."
            />

            <div style={{ display: "flex", gap: "8px", flexWrap: "wrap" }}>
              <Tag color={panorama360Url ? "green" : "default"}>
                {panorama360Url
                  ? isExternalLink
                    ? "Đã có link 360"
                    : "Đã có ảnh 360"
                  : "Chưa có nội dung 360"}
              </Tag>
              {tour?.panorama360UpdatedAt ? (
                <Tag color="blue">
                  Cập nhật:{" "}
                  {new Date(tour.panorama360UpdatedAt).toLocaleString("vi-VN")}
                </Tag>
              ) : null}
            </div>

            {panorama360Url ? (
              isExternalLink ? (
                <Alert
                  type="success"
                  showIcon
                  message="Đã gắn link 360"
                  description={panorama360Url}
                />
              ) : (
                <Image
                  src={panorama360Url}
                  alt="Panorama 360"
                  width="100%"
                  height={240}
                  style={{
                    borderRadius: "8px",
                    border: "1px solid var(--border)",
                    objectFit: "cover",
                  }}
                />
              )
            ) : (
              <div
                style={{
                  width: "100%",
                  minHeight: "180px",
                  border: "1px dashed var(--border)",
                  borderRadius: "8px",
                  display: "flex",
                  justifyContent: "center",
                  alignItems: "center",
                  color: "var(--gray-text)",
                  padding: "20px",
                  textAlign: "center",
                }}
              >
                Tour này hiện chưa có nội dung tham quan 360 độ.
              </div>
            )}

            <Form.Item
              label="Tải ảnh 360"
              extra="Chỉ chấp nhận ảnh panorama, tối đa 20MB."
              style={{ marginBottom: 0 }}
            >
              <input
                ref={fileInputRef}
                type="file"
                accept="image/*"
                onChange={handleSelectFile}
                disabled={isUploading || isRemoving || isSavingLink}
              />
            </Form.Item>

            <Form.Item
              label="Hoặc dán link 360"
              extra={`Ví dụ: ${DEFAULT_HCMC_360_URL}`}
              style={{ marginBottom: 0 }}
            >
            <Input.TextArea
              rows={3}
              value={panorama360Url || ""}
              onChange={(event) => setPanorama360Url(event.target.value.trim())}
              placeholder={DEFAULT_HCMC_360_URL}
            />
          </Form.Item>

          <Space wrap>
              <Button onClick={() => setPanorama360Url(DEFAULT_SAMPLE_PANORAMA_IMAGE_URL)}>
                Dùng ảnh mẫu 360
              </Button>
              <Button onClick={() => setPanorama360Url(DEFAULT_HCMC_360_URL)}>
                Dùng link HCMC 3D
              </Button>
              <Button
                type="primary"
                onClick={() => handleSaveLink(panorama360Url)}
                disabled={!panorama360Url}
                loading={isSavingLink}
              >
                Lưu link 360
              </Button>
              <Button onClick={handleOpenPreview} disabled={!panorama360Url}>
                {isExternalLink ? "Mở link 360" : "Xem thử 360"}
              </Button>
              <Button
                danger
                onClick={handleRemovePanorama}
                disabled={!panorama360Url}
                loading={isRemoving}
              >
                Xóa nội dung 360
              </Button>
              {isUploading ? <Tag color="processing">Đang tải ảnh...</Tag> : null}
            </Space>
          </Space>
        )}
      </Modal>

      <Modal
        open={isPreviewOpen}
        onCancel={() => setIsPreviewOpen(false)}
        footer={null}
        title="Xem thử ảnh 360"
        width={1000}
        centered
      >
        {!isExternalLink && panorama360Url ? (
          <img
            src={panorama360Url}
            alt="Panorama 360 preview"
            style={{
              width: "100%",
              maxHeight: "70vh",
              objectFit: "contain",
              borderRadius: "8px",
            }}
          />
        ) : null}
      </Modal>
    </>
  );
}
