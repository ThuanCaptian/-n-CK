import { useEffect, useMemo, useState } from "react";
import productImage from "../../assets/images/product.jpg";

export default function PassTicketCoverImage({
  src,
  alt,
  height = 220,
  borderRadius = 10,
}) {
  const resolvedFallback = useMemo(() => productImage, []);
  const [imageSrc, setImageSrc] = useState(src || resolvedFallback);

  useEffect(() => {
    setImageSrc(src || resolvedFallback);
  }, [resolvedFallback, src]);

  return (
    <div
      style={{
        width: "100%",
        height,
        borderRadius,
        overflow: "hidden",
        background: "#f3f4f6",
      }}
    >
      <img
        src={imageSrc || resolvedFallback}
        alt={alt || "pass-ticket-thumbnail"}
        onError={() => setImageSrc(resolvedFallback)}
        style={{
          width: "100%",
          height: "100%",
          objectFit: "cover",
          display: "block",
        }}
      />
    </div>
  );
}
