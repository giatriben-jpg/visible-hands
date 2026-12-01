# Visible Hands (Fabric 1.16.5)

Mod client-side: hiển thị cánh tay của người chơi ở góc nhìn thứ nhất khi đang cầm item
(vanilla chỉ vẽ tay khi tay trống hoặc cầm bản đồ).

- Dùng đúng skin, tay áo và kiểu tay (Steve / Alex) của người chơi.
- Hỗ trợ cả tay chính và tay phụ, tự đảo theo người chơi thuận tay trái/phải.
- Phím **H**: bật/tắt mod. Phím "Reload config" (mặc định chưa gán): tải lại file cấu hình.

## Yêu cầu

- JDK 8 trở lên (khuyến nghị JDK 11 hoặc 17 để chạy Gradle; code biên dịch ra Java 8)
- Minecraft 1.16.5, Fabric Loader >= 0.11.3, Fabric API 0.42.0+1.16

## Build

Project đã kèm Gradle wrapper (Gradle 7.3.3). Chạy:

- Linux/macOS: `./gradlew build`
- Windows: `gradlew build`

Hoặc mở thư mục này bằng IntelliJ IDEA rồi chạy task `build`. Lần build đầu cần internet
để tải Minecraft, mappings và Fabric API. Để thử trực tiếp trong game: `./gradlew runClient`.

File mod nằm ở `build/libs/visible-hands-1.0.0.jar` (không dùng file `-sources`).
Chép vào thư mục `mods` cùng với Fabric API.

## Chỉnh vị trí tay

File: `.minecraft/config/visiblehands.json`

| Trường | Ý nghĩa |
| --- | --- |
| `enabled` | Bật/tắt mod |
| `renderOffhand` | Vẽ tay phụ khi cầm item ở tay phụ |
| `renderWhileUsing` | Vẫn vẽ tay khi đang ăn/kéo cung/đỡ khiên |
| `offsetX` | Dương = đẩy tay ra xa tâm màn hình |
| `offsetY` | Dương = đẩy tay lên trên |
| `offsetZ` | Dương = kéo tay lại gần camera |

Sửa file, vào game, gán phím "Reload config" rồi bấm để thấy thay đổi ngay (không cần khởi động lại).
Gợi ý: thử các bước nhỏ như 0.05 – 0.1.

## Cách hoạt động

`HeldItemRendererMixin` chèn vào đầu `HeldItemRenderer#renderFirstPersonItem`. Nếu tay đang cầm
item (không phải bản đồ/nỏ), mod gọi lại hàm vẽ cánh tay của vanilla (`renderArmHoldingItem`)
với cùng tiến độ đổi item và vung tay, rồi để vanilla vẽ item như bình thường.
