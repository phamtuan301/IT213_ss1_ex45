1. Dữ liệu đầu vào

Hệ thống xử lý:

10.000 hóa đơn/ngày
Input trung bình: 1.500 tokens/hóa đơn
Output trung bình: 500 tokens/hóa đơn
30 ngày/tháng.
Tổng token mỗi ngày

Input:

10.000×1.500=15.000.000

→ 15 triệu input tokens/ngày

Output:

10.000×500=5.000.000

→ 5 triệu output tokens/ngày

2. Mô hình A — Direct API DeepSeek Chat

Giá:

Input: $0.14 / 1M tokens
Output: $0.28 / 1M tokens
Chi phí Input/ngày
15×0.14=$2.10
Chi phí Output/ngày
5×0.28=$1.40
Tổng chi phí/ngày
2.10+1.40=
$3.50
​

Tổng chi phí/tháng
3.50×30=
$105
​


Vậy:

Mô hình A	Chi phí
Input/ngày	$2.10
Output/ngày	$1.40
Tổng/ngày	$3.50
Tổng/30 ngày	$105
3. Mô hình B — OpenRouter + Gemini 2.5 Flash

Giá:

Input: $0.075 / 1M tokens
Output: $0.30 / 1M tokens
Chi phí Input/ngày
15×0.075=$1.125
Chi phí Output/ngày
5×0.30=$1.50
Tổng chi phí/ngày
1.125+1.50=
$2.625
​

Tổng chi phí/tháng
2.625×30=
$78.75
​

Mô hình B	Chi phí
Input/ngày	$1.125
Output/ngày	$1.50
Tổng/ngày	$2.625
Tổng/30 ngày	$78.75
So sánh ban đầu
105−78.75=$26.25/th
a
ˊ
ng

Mô hình B tiết kiệm:

105
26.25
​

×100%=
25%
​


→ Nếu chỉ xét chi phí API cơ bản, B rẻ hơn A 25%.

4. Điều chỉnh chi phí Mô hình B do Retry

Đề bài cho:

API Aggregator có tỷ lệ lỗi/mất kết nối 0,5%, gây ra retry tốn thêm khoảng 5% tổng số token đầu vào hàng ngày.

Ở đây cần sử dụng trực tiếp giả định retry làm tăng 5% tổng input tokens, không lấy 0,5% × 5%.

Input phát sinh thêm

Input ban đầu:

15.000.000

Retry thêm 5%:

15.000.000×5%=750.000

Vậy tổng input thực tế:

15.000.000+750.000=15.750.000

hay:

15.75M
Chi phí Input mới
15.75×0.075=$1.18125

Output vẫn theo giả định bài toán là:

5M

Chi phí output:

5×0.30=$1.50
Tổng chi phí B sau Retry
1.18125+1.50=
$2.68125/ng
a
ˋ
y
​

Chi phí 30 ngày
2.68125×30=
$80.4375/th
a
ˊ
ng
​


≈ $80.44/tháng
Phân tích kiến trúc: Direct API vs Aggregator

Tuy nhiên, với một hệ thống doanh nghiệp chạy lâu dài, không nên chọn chỉ dựa vào giá/token.

A. Vendor Lock-in
Mô hình A — Direct API

Ứng dụng gọi trực tiếp:

Application
↓
DeepSeek API

Ưu điểm:

Kiến trúc đơn giản.
Ít thành phần trung gian.
Ít phụ thuộc vào bên thứ ba.

Nhược điểm:

Dễ phụ thuộc sâu vào API của DeepSeek.
Nếu sau này muốn chuyển sang Gemini, OpenAI hoặc model khác, có thể phải thay đổi integration.
Việc chuyển provider có thể ảnh hưởng đến API client, authentication, model configuration và behavior.
Mô hình B — Aggregator
Application
↓
OpenRouter
↓
Gemini

Ưu điểm lớn là có thể tạo abstraction:

Application
↓
AI Gateway / Aggregator
↓
┌────┼────┬────┐
↓    ↓    ↓    ↓
Gemini DeepSeek OpenAI ...

Nếu thiết kế tốt, application chỉ cần biết một interface AI Gateway.

Nhưng lại phát sinh:

Aggregator lock-in

Ứng dụng phụ thuộc vào OpenRouter như một lớp trung gian.

Giải pháp: tạo một abstraction layer trong backend, ví dụ:

InvoiceService
↓
AiProvider interface
↓
AiGatewayService
↓
OpenRouter / DeepSeek / Gemini

Khi đó có thể thay provider mà ít ảnh hưởng business logic.

7. Latency
   Direct API
   Application → DeepSeek

Chỉ có một chặng mạng chính.

→ Thông thường có khả năng latency thấp hơn và dễ đo lường hơn.

Aggregator
Application
↓
OpenRouter
↓
Gemini
↓
OpenRouter
↓
Application

Có thêm một tầng network/service.

Điều này có thể làm tăng:

Network latency.
Processing overhead.
Thời gian retry/failover.

Tuy nhiên, Aggregator có thể cung cấp khả năng routing/fallback nên trong một số tình huống tổng thời gian xử lý thực tế vẫn có thể tốt hơn nếu provider chính gặp sự cố.

8. SLA và độ ổn định

Đây là yếu tố rất quan trọng với hệ thống xử lý 10.000 hóa đơn/ngày.

Direct API

Ưu điểm:

Ít dependency hơn.
Đường đi request đơn giản.
Dễ xác định nguyên nhân khi xảy ra lỗi.

Nhược điểm:

DeepSeek gặp sự cố
↓
Application bị ảnh hưởng trực tiếp
Aggregator

Có thêm một dependency:

Application
↓
OpenRouter
↓
Gemini

Có nghĩa là hệ thống phụ thuộc vào cả OpenRouter và Gemini.

Nhưng nếu Aggregator cung cấp routing/fallback tốt:

                 ┌→ Gemini
Application → Gateway
├→ DeepSeek
└→ Provider khác

thì có thể tăng khả năng resilience.
Nếu chỉ xét chi phí, nên chọn:

Mô hình B — OpenRouter + Gemini 2.5 Flash

vì:

$105→$80.44/th
a
ˊ
ng

sau khi tính thêm retry, vẫn tiết kiệm khoảng:

23.4%
​


Tuy nhiên, với hệ thống production lâu dài, lựa chọn tốt nhất không phải đơn giản là "B rẻ hơn nên chọn B".

Khuyến nghị kiến trúc: sử dụng AI abstraction layer ở phía backend để business logic không phụ thuộc trực tiếp vào OpenRouter, Gemini hay DeepSeek.

                  ┌→ OpenRouter → Gemini
Invoice Service → AI Gateway
└→ Direct API → DeepSeek

Như vậy hệ thống có thể tận dụng chi phí thấp và khả năng linh hoạt của Aggregator, đồng thời vẫn giữ khả năng chuyển sang Direct API khi cần tối ưu latency, SLA hoặc giảm dependency.