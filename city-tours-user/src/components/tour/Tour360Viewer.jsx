import { useEffect, useRef, useState } from "react";
import { Alert, Spin } from "antd";
import { Viewer } from "@photo-sphere-viewer/core";
import "@photo-sphere-viewer/core/index.css";

export default function Tour360Viewer({ panoramaUrl, isOpen }) {
  const containerRef = useRef(null);
  const viewerRef = useRef(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let cancelled = false;

    if (!isOpen || !panoramaUrl || !containerRef.current) {
      return undefined;
    }

    setIsLoading(true);
    setError("");

    const preloadImage = new window.Image();
    preloadImage.crossOrigin = "anonymous";

    preloadImage.onload = () => {
      if (cancelled || !containerRef.current) {
        return;
      }

      try {
        viewerRef.current = new Viewer({
          container: containerRef.current,
          panorama: panoramaUrl,
          mousewheelCtrlKey: false,
          touchmoveTwoFingers: false,
          navbar: ["zoom", "move", "fullscreen"],
        });
        setIsLoading(false);
      } catch (viewerError) {
        setError("Không thể khởi tạo chế độ xem 360 độ.");
        setIsLoading(false);
      }
    };

    preloadImage.onerror = () => {
      if (cancelled) {
        return;
      }

      setError("Không thể tải ảnh panorama 360 độ.");
      setIsLoading(false);
    };

    preloadImage.src = panoramaUrl;

    return () => {
      cancelled = true;
      preloadImage.onload = null;
      preloadImage.onerror = null;

      if (viewerRef.current) {
        viewerRef.current.destroy();
        viewerRef.current = null;
      }
    };
  }, [isOpen, panoramaUrl]);

  return (
    <div
      style={{
        position: "relative",
        width: "100%",
        minHeight: "70vh",
        borderRadius: "12px",
        overflow: "hidden",
        background: "#101418",
      }}
    >
      {isLoading ? (
        <div
          style={{
            position: "absolute",
            inset: 0,
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
            zIndex: 2,
            background: "rgba(16, 20, 24, 0.72)",
          }}
        >
          <Spin size="large" />
        </div>
      ) : null}

      {error ? (
        <div
          style={{
            position: "absolute",
            inset: 0,
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
            padding: "24px",
            zIndex: 3,
          }}
        >
          <Alert
            message="Không xem được ảnh 360"
            description={error}
            type="error"
            showIcon
          />
        </div>
      ) : null}

      <div
        ref={containerRef}
        style={{
          width: "100%",
          height: "70vh",
          visibility: error ? "hidden" : "visible",
        }}
      />
    </div>
  );
}
