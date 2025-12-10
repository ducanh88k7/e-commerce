package com.ecom.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j
public class VietQRService {

    // Cấu hình thông tin tài khoản ngân hàng (lấy từ application.properties)
    @Value("${vietqr.bank.id:970422}") // Mã ngân hàng (VD: 970422 = MB Bank)
    private String bankId;

    @Value("${vietqr.account.number:0911713363}") // Số tài khoản
    private String accountNumber;

    @Value("${vietqr.account.name:NGUYEN DUC ANH}") // Tên chủ tài khoản
    private String accountName;

    @Value("${vietqr.template:compact}") // Template: compact hoặc compact2
    private String template;

    /**
     * Tạo URL cho VietQR image
     *
     * @param amount Số tiền (VND)
     * @param orderId ID đơn hàng
     * @param description Mô tả giao dịch
     * @return URL của ảnh QR code
     */
    public String generateQRCodeUrl(Long amount, String orderId, String description) {
        try {
            // Format nội dung chuyển khoản
            String transferContent = String.format("DH%s %s", orderId, description);
            String encodedContent = URLEncoder.encode(transferContent, StandardCharsets.UTF_8.toString());
            String encodedAccountName = URLEncoder.encode(accountName, StandardCharsets.UTF_8.toString());

            // VietQR API URL (Free, không cần đăng ký)
            String qrUrl = String.format(
                    "https://img.vietqr.io/image/%s-%s-%s.png?amount=%d&addInfo=%s&accountName=%s",
                    bankId,
                    accountNumber,
                    template,
                    amount,
                    encodedContent,
                    encodedAccountName
            );

            log.info("✅ Generated VietQR URL for order: {} - Amount: {} VND", orderId, amount);
            return qrUrl;

        } catch (UnsupportedEncodingException e) {
            log.error("❌ Error generating QR URL", e);
            throw new RuntimeException("Failed to generate QR code");
        }
    }

    /**
     * Tạo QR Payment Response với đầy đủ thông tin
     */
    public QRPaymentInfo generateQRPaymentInfo(Long amount, String orderId) {
        String qrUrl = generateQRCodeUrl(amount, orderId, "Thanh toan don hang");

        return new QRPaymentInfo(
                qrUrl,
                bankId,
                accountNumber,
                accountName,
                amount,
                String.format("DH%s Thanh toan don hang", orderId),
                15 // QR code hết hạn sau 15 phút
        );
    }

    /**
     * Kiểm tra giao dịch có thành công không
     * (Cần tích hợp với API của ngân hàng hoặc webhook)
     */
    public boolean verifyTransaction(String orderId, Long amount) {
        // TODO: Tích hợp với Bank API hoặc Webhook
        // Hiện tại return false - admin phải xác nhận thủ công
        log.warn("⚠️ Transaction verification not implemented - requires manual confirmation");
        return false;
    }

    // DTO class
    public static class QRPaymentInfo {
        private String qrCodeUrl;
        private String bankId;
        private String accountNumber;
        private String accountName;
        private Long amount;
        private String transferContent;
        private Integer expiryMinutes;

        public QRPaymentInfo(String qrCodeUrl, String bankId, String accountNumber,
                             String accountName, Long amount, String transferContent,
                             Integer expiryMinutes) {
            this.qrCodeUrl = qrCodeUrl;
            this.bankId = bankId;
            this.accountNumber = accountNumber;
            this.accountName = accountName;
            this.amount = amount;
            this.transferContent = transferContent;
            this.expiryMinutes = expiryMinutes;
        }

        // Getters
        public String getQrCodeUrl() { return qrCodeUrl; }
        public String getBankId() { return bankId; }
        public String getAccountNumber() { return accountNumber; }
        public String getAccountName() { return accountName; }
        public Long getAmount() { return amount; }
        public String getTransferContent() { return transferContent; }
        public Integer getExpiryMinutes() { return expiryMinutes; }
    }
}