# DRAGON FISH AUTO PRO V1.0 — Android prototype

## Đã bổ sung trong bản source này
- Đọc màn hình bằng `AccessibilityService.takeScreenshot()` (Android 11+, không cần ROOT/MediaProjection).
- Bộ phân tích màu HSV trên ROI do người dùng hiệu chuẩn; ROI chỉ dành cho thanh cong phía trên nút tròn hình cá, tuyệt đối không đọc dây câu.
- Lọc nhiễu bằng yêu cầu hai khung hình liên tiếp cùng màu và ngưỡng confidence.
- Nút BẮT ĐẦU AUTO / DỪNG AUTO.
- Hiệu chuẩn theo phần trăm màn hình cho ROI và tâm nút cá.
- Điền sẵn tọa độ tham khảo dựa trên ảnh người dùng gửi: ROI X=28%, Y=71%, W=41%, H=6%; tâm nút cá X=50%, Y=88%. Đây chỉ là điểm bắt đầu để kiểm tra trên đúng máy.
- Thao tác chạm có thời lượng hữu hạn: xanh giữ theo nhịp lặp ngắn; vàng chạm ngắn; đỏ/không rõ màu không phát sinh thao tác mới.

## Quy tắc đã xác nhận
- Xanh = giữ chạm.
- Vàng = chạm/nhả ngắn có kiểm soát.
- Đỏ = nhả.
- Lực căng cao = ưu tiên nhả.
- Không rõ màu / confidence thấp = không thao tác.

## Cài đặt và sử dụng
1. Cài ứng dụng trên Android 11 trở lên.
2. Mở ứng dụng, vào Cài đặt Trợ năng và bật `Dragon Fish Auto Pro - Điều khiển`.
3. Nhập tọa độ ROI của thanh cong và tâm nút cá theo phần trăm toàn màn hình (0–100), sau đó lưu.
4. Mở game, quay lại ứng dụng và nhấn BẮT ĐẦU AUTO; chuyển lại game.
5. Nhấn DỪNG AUTO trong ứng dụng để ngừng điều khiển.

## Hiệu chuẩn bắt buộc
Không có tọa độ ROI/nút cá phổ quát cho mọi máy, độ phân giải hoặc giao diện game. Không nhập tọa độ ước chừng. ROI phải ôm phần màu của thanh cong, không bao gồm dây câu/nút cá. Tọa độ nút cá phải đúng tâm nút.

## Giới hạn / việc cần kiểm thử thực tế
- Chưa thể xác nhận APK đã build hoặc chạy trên thiết bị trong môi trường hiện tại (không có Android SDK/Gradle).
- Cần kiểm tra khả năng chụp màn hình của game mục tiêu; một số nội dung bảo vệ có thể trả về ảnh đen.
- Chưa có bộ nhận diện riêng cho chỉ báo “nộ” nếu chỉ báo đó nằm ngoài ROI thanh cong; chưa có cảm biến lực căng độc lập. Không dùng tỷ lệ pixel đỏ làm lực căng giả; hiện tại màu đỏ trong thanh cong trực tiếp kích hoạt nhả theo quy tắc đã xác nhận.
- Cử chỉ giữ được chia thành các nhịp hữu hạn để tránh giữ vô hạn; nhả sẽ ngừng phát cử chỉ mới, cử chỉ đang chạy kết thúc tối đa sau 850 ms.
- Cần hiệu chuẩn và thử ở môi trường an toàn trước khi bật auto trong phiên câu thật.

## Build
Mở thư mục bằng Android Studio với Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compile SDK 35. Chạy unit tests rồi build APK debug. Thiết bị cần Android 11 trở lên.
