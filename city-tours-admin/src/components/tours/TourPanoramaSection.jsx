import { useMemo, useRef, useState } from "react";
import {
  Alert,
  Button,
  Card,
  Form,
  Image,
  Input,
  Modal,
  Space,
  Tag,
  notification,
} from "antd";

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

export default function TourPanoramaSection({
  panorama360Url,
  persistedPanorama360Url = "",
  onChangePanorama,
  onUploadPanorama,
  onRemovePersistedPanorama,
}) {
  const fileInputRef = useRef(null);
  const [isUploading, setIsUploading] = useState(false);
  const [isRemoving, setIsRemoving] = useState(false);
  const [isPreviewOpen, setIsPreviewOpen] = useState(false);

  const hasPanorama = Boolean(panorama360Url);
  const isPersistedPanorama =
    Boolean(persistedPanorama360Url) &&
    panorama360Url === persistedPanorama360Url;
  const isExternalLink = isExternalPanoramaLink(panorama360Url);

  const statusTag = useMemo(() => {
    if (hasPanorama) {
      return (
        <Tag color="green">
          {isExternalLink ? "Đã có link 360" : "Đã có ảnh 360"}
        </Tag>
      );
    }

    return <Tag color="default">Chưa có nội dung 360</Tag>;
  }, [hasPanorama, isExternalLink]);

  const resetFileInput = () => {
    if (fileInputRef.current) {
      fileInputRef.current.value = "";
    }
  };

  const handleSelectFile = async (event) => {
    const file = event.target.files?.[0];

    if (!file) {
      return;
    }

    try {
      await validatePanoramaFile(file);
      setIsUploading(true);
      const uploadedUrl = await onUploadPanorama(file);

      if (uploadedUrl) {
        onChangePanorama(uploadedUrl);
        notification.success({
          message: "Tải ảnh 360 thành công",
          description: "Ảnh 360 đã sẵn sàng để lưu cùng tour.",
        });
      }
    } catch (error) {
      notification.error({
        message: "Không thể tải ảnh 360",
        description: error?.message || "Đã xảy ra lỗi khi xử lý ảnh 360.",
      });
      resetFileInput();
    } finally {
      setIsUploading(false);
    }
  };

  const handleRemovePanorama = async () => {
    try {
      setIsRemoving(true);

      if (isPersistedPanorama && onRemovePersistedPanorama) {
        await onRemovePersistedPanorama();
      }

      onChangePanorama("");
      resetFileInput();

      notification.success({
        message: "Đã xóa nội dung 360",
        description: "Nội dung 360 của tour đã được cập nhật.",
      });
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
    if (!hasPanorama) {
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
      <Card
        title="Ảnh / Link 360"
        size="small"
        style={{ marginBottom: "20px" }}
        extra={statusTag}
      >
        <Space direction="vertical" size={16} style={{ width: "100%" }}>
          <Alert
            type="info"
            showIcon
            message="Có thể dùng ảnh panorama hoặc link 360 ngoài hệ thống"
            description="Khuyến nghị dùng ảnh panorama tỷ lệ 2:1. Với link ngoài như map3d.visithcmc.vn, hệ thống sẽ mở ở tab mới vì website đó chặn nhúng iframe."
          />

          {hasPanorama ? (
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
              Chưa có nội dung tham quan 360 độ cho tour này.
            </div>
          )}

          <Form.Item
            label="Tải ảnh 360"
            style={{ marginBottom: 0 }}
            extra="Chỉ chấp nhận ảnh panorama, tối đa 20MB."
          >
            <input
              ref={fileInputRef}
              type="file"
              accept="image/*"
              onChange={handleSelectFile}
              disabled={isUploading || isRemoving}
            />
          </Form.Item>

          <Form.Item
            label="Hoặc dán link 360"
            style={{ marginBottom: 0 }}
            extra={`Ví dụ: ${DEFAULT_HCMC_360_URL}`}
          >
            <Input.TextArea
              rows={3}
              value={panorama360Url || ""}
              onChange={(event) => onChangePanorama(event.target.value.trim())}
              placeholder={DEFAULT_HCMC_360_URL}
            />
          </Form.Item>

          <Space wrap>
            <Button onClick={() => onChangePanorama(DEFAULT_SAMPLE_PANORAMA_IMAGE_URL)}>
              Dùng ảnh mẫu 360
            </Button>
            <Button onClick={() => onChangePanorama(DEFAULT_HCMC_360_URL)}>
              Dùng link HCMC 3D
            </Button>
            <Button onClick={handleOpenPreview} disabled={!hasPanorama}>
              {isExternalLink ? "Mở link 360" : "Xem thử 360"}
            </Button>
            <Button
              danger
              onClick={handleRemovePanorama}
              disabled={!hasPanorama}
              loading={isRemoving}
            >
              Xóa nội dung 360
            </Button>
            {isUploading ? <Tag color="processing">Đang tải ảnh...</Tag> : null}
          </Space>
        </Space>
      </Card>

      <Modal
        open={isPreviewOpen}
        onCancel={() => setIsPreviewOpen(false)}
        footer={null}
        title="Xem thử ảnh 360"
        width={1000}
        centered
      >
        {!isExternalLink && hasPanorama ? (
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
