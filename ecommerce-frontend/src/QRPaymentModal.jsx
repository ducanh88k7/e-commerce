import React, { useState, useEffect } from 'react';
import { X, Download, Copy, CheckCircle, Clock, AlertCircle } from 'lucide-react';

const QRPaymentModal = ({ orderData, onClose, onPaymentComplete }) => {
  const [timeLeft, setTimeLeft] = useState(900); // 15 minutes in seconds
  const [copied, setCopied] = useState(false);
  const [isConfirming, setIsConfirming] = useState(false);

  // Kiểm tra orderData có tồn tại không
  if (!orderData) {
    return null;
  }

  const { qrPaymentInfo, orderNumber, totalAmount, orderId } = orderData;

  // Kiểm tra qrPaymentInfo có tồn tại không
  if (!qrPaymentInfo) {
    return (
      <div className="fixed inset-0 bg-black bg-opacity-60 flex items-center justify-center z-50 p-4">
        <div className="bg-white rounded-2xl shadow-2xl p-6 max-w-md">
          <div className="text-center">
            <h3 className="text-xl font-bold text-red-600 mb-2">Lỗi</h3>
            <p className="text-gray-600 mb-4">Không thể tạo mã QR thanh toán</p>
            <button
              onClick={onClose}
              className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
            >
              Đóng
            </button>
          </div>
        </div>
      </div>
    );
  }

  useEffect(() => {
    const timer = setInterval(() => {
      setTimeLeft((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, []);

  const formatTime = (seconds) => {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  };

  const copyToClipboard = (text, field) => {
    navigator.clipboard.writeText(text);
    setCopied(field);
    setTimeout(() => setCopied(false), 2000);
  };

  const downloadQR = () => {
    const link = document.createElement('a');
    link.href = qrPaymentInfo.qrCodeUrl;
    link.download = `QR_${orderNumber}.png`;
    link.click();
  };

  const handleConfirmPayment = async () => {
    setIsConfirming(true);
    try {
      // Gọi API để xác nhận thanh toán
      await onPaymentComplete(orderId);
    } catch (err) {
      alert('Lỗi: ' + err.message);
      setIsConfirming(false);
    }
  };

  const getBankName = (bankId) => {
    const banks = {
      '970422': 'MB Bank',
      '970436': 'Vietcombank',
      '970407': 'Techcombank',
      '970415': 'VietinBank',
      '970416': 'ACB',
      '970423': 'TPBank'
    };
    return banks[bankId] || 'Ngân hàng';
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-60 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md max-h-[95vh] overflow-y-auto">
        {/* Header */}
        <div className="bg-gradient-to-r from-blue-600 to-blue-700 text-white p-6 rounded-t-2xl">
          <div className="flex justify-between items-start">
            <div>
              <h2 className="text-2xl font-bold mb-1">Quét mã QR để thanh toán</h2>
              <p className="text-blue-100 text-sm">Đơn hàng: {orderNumber}</p>
            </div>
            <button
              onClick={onClose}
              className="p-2 hover:bg-blue-800 rounded-full transition"
            >
              <X className="w-6 h-6" />
            </button>
          </div>

          {/* Timer */}
          <div className="mt-4 bg-white bg-opacity-20 rounded-lg p-3 flex items-center gap-3">
            <Clock className="w-5 h-5" />
            <div className="flex-1">
              <p className="text-xs text-blue-100">Thời gian còn lại</p>
              <p className="text-2xl font-bold">{formatTime(timeLeft)}</p>
            </div>
            {timeLeft < 300 && (
              <AlertCircle className="w-6 h-6 text-yellow-300 animate-pulse" />
            )}
          </div>
        </div>

        <div className="p-6 space-y-6">
          {/* QR Code */}
          <div className="bg-gray-50 rounded-xl p-6 text-center">
            <div className="bg-white inline-block p-4 rounded-lg shadow-lg">
              <img
                src={qrPaymentInfo.qrCodeUrl}
                alt="VietQR Code"
                className="w-64 h-64 mx-auto"
              />
            </div>
            <button
              onClick={downloadQR}
              className="mt-4 flex items-center justify-center gap-2 mx-auto px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
            >
              <Download className="w-4 h-4" />
              Tải mã QR
            </button>
          </div>

          {/* Amount */}
          <div className="bg-green-50 border-2 border-green-200 rounded-xl p-4">
            <p className="text-sm text-green-700 mb-1">Số tiền cần thanh toán</p>
            <p className="text-3xl font-bold text-green-800">
              {totalAmount.toLocaleString('vi-VN')} VND
            </p>
          </div>

          {/* Bank Info */}
          <div className="space-y-3">
            <h3 className="font-semibold text-gray-800 flex items-center gap-2">
              <span className="w-8 h-8 bg-blue-100 rounded-full flex items-center justify-center text-blue-600 text-sm font-bold">
                ℹ️
              </span>
              Thông tin chuyển khoản
            </h3>

            <div className="space-y-2">
              {/* Bank Name */}
              <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                <span className="text-gray-600 text-sm">Ngân hàng</span>
                <span className="font-semibold">{getBankName(qrPaymentInfo.bankId)}</span>
              </div>

              {/* Account Number */}
              <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                <span className="text-gray-600 text-sm">Số tài khoản</span>
                <div className="flex items-center gap-2">
                  <span className="font-mono font-semibold">{qrPaymentInfo.accountNumber}</span>
                  <button
                    onClick={() => copyToClipboard(qrPaymentInfo.accountNumber, 'account')}
                    className="p-1 hover:bg-gray-200 rounded transition"
                  >
                    {copied === 'account' ? (
                      <CheckCircle className="w-4 h-4 text-green-600" />
                    ) : (
                      <Copy className="w-4 h-4 text-gray-600" />
                    )}
                  </button>
                </div>
              </div>

              {/* Account Name */}
              <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                <span className="text-gray-600 text-sm">Chủ tài khoản</span>
                <span className="font-semibold">{qrPaymentInfo.accountName}</span>
              </div>

              {/* Transfer Content */}
              <div className="flex justify-between items-center p-3 bg-yellow-50 border border-yellow-200 rounded-lg">
                <span className="text-yellow-800 text-sm font-medium">Nội dung CK</span>
                <div className="flex items-center gap-2">
                  <span className="font-mono font-bold text-yellow-900">
                    {qrPaymentInfo.transferContent}
                  </span>
                  <button
                    onClick={() => copyToClipboard(qrPaymentInfo.transferContent, 'content')}
                    className="p-1 hover:bg-yellow-100 rounded transition"
                  >
                    {copied === 'content' ? (
                      <CheckCircle className="w-4 h-4 text-green-600" />
                    ) : (
                      <Copy className="w-4 h-4 text-yellow-700" />
                    )}
                  </button>
                </div>
              </div>
            </div>
          </div>

          {/* Instructions */}
          <div className="bg-blue-50 border border-blue-200 rounded-xl p-4">
            <h4 className="font-semibold text-blue-900 mb-3">📱 Hướng dẫn thanh toán</h4>
            <ol className="space-y-2 text-sm text-blue-800">
              <li className="flex gap-2">
                <span className="font-bold">1.</span>
                <span>Mở app ngân hàng và chọn "Quét mã QR"</span>
              </li>
              <li className="flex gap-2">
                <span className="font-bold">2.</span>
                <span>Quét mã QR phía trên (thông tin sẽ tự động điền)</span>
              </li>
              <li className="flex gap-2">
                <span className="font-bold">3.</span>
                <span>Kiểm tra thông tin và xác nhận chuyển khoản</span>
              </li>
              <li className="flex gap-2">
                <span className="font-bold">4.</span>
                <span>Đơn hàng sẽ tự động được xác nhận sau khi thanh toán thành công</span>
              </li>
            </ol>
          </div>

          {/* Action Buttons */}
          <div className="space-y-3">
            <button
              onClick={handleConfirmPayment}
              disabled={isConfirming}
              className="w-full px-6 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 font-semibold transition flex items-center justify-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isConfirming ? (
                <>
                  <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
                  Đang xác nhận...
                </>
              ) : (
                <>
                  <CheckCircle className="w-5 h-5" />
                  Tôi đã thanh toán
                </>
              )}
            </button>
            <button
              onClick={onClose}
              disabled={isConfirming}
              className="w-full px-6 py-3 border border-gray-300 rounded-lg hover:bg-gray-50 font-semibold transition disabled:opacity-50"
            >
              Đóng
            </button>
          </div>

          {/* Warning */}
          <div className="text-xs text-gray-500 text-center">
            ⚠️ Lưu ý: Vui lòng <span className="font-bold text-red-600">KHÔNG thay đổi</span> nội dung chuyển khoản
            để đơn hàng được xử lý nhanh chóng
          </div>
        </div>
      </div>
    </div>
  );
};

export default QRPaymentModal;