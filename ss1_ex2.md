Tokenization là quá trình biến văn bản đầu vào thành các token để mô hình LLM có thể xử lý.

Token không nhất thiết tương ứng với một từ. Một token có thể là:

Một ký tự.
Một phần của từ.
Một từ hoàn chỉnh.
Dấu câu hoặc khoảng trắng tùy tokenizer.

Ví dụ đơn giản:

"I love programming"
↓
Tokenizer
↓
["I", " love", " programming"]

Sau đó các token được chuyển thành các ID số để đưa vào mô hình.

Đối với tiếng Việt, tokenizer thường phải chia nhỏ từ thành nhiều token hơn so với tiếng Anh. Nguyên nhân chính là cách biểu diễn từ và mức độ phổ biến của các chuỗi ký tự trong dữ liệu huấn luyện.
