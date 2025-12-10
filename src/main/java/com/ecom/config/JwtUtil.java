package com.ecom.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey SECRET_KEY ;
    private final Long EXPIRATION_TIME ;

    // CONSTRUCTOR MỚI: Đọc giá trị từ application.properties
    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") Long expirationTime
    ) {
        // Chuyển chuỗi Base64 cố định thành SecretKey
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.SECRET_KEY = Keys.hmacShaKeyFor(keyBytes);
        this.EXPIRATION_TIME = expirationTime;
    }
    public String generateToken(String email,Long userId,String role){
        return Jwts.builder()
                .setSubject(email)  //  Đặt chủ thể (Subject) của token, thường là định danh duy nhất của người dùng (ở đây là Email).
                .setIssuedAt(new Date()) // Đặt thời gian phát hành (Issued At), là thời điểm token được tạo.
                .setExpiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME)) // Đặt thời gian hết hạn (Expiration) (Thời gian hiện tại + 24 giờ).
                .claim("userId",userId) //Thêm tuyên bố tùy chỉnh (Custom Claim) để lưu trữ ID người dùng.
                .claim("role",role) //Thêm tuyên bố tùy chỉnh để lưu trữ vai trò (Role) của người dùng (ví dụ: "ADMIN", "CUSTOMER").
                .signWith(this.SECRET_KEY,SignatureAlgorithm.HS256) //Ký token bằng Khóa bí mật đã tạo ở trên.
                .compact();//Hoàn tất việc xây dựng và chuyển đổi token thành chuỗi nén (chuỗi JWT cuối cùng).

    }

    public Claims extractClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(this.SECRET_KEY) // Thiết lập khóa bí mật để xác minh chữ ký
                .build() // Xây dựng đối tượng JwtParser
                // QUAN TRỌNG: Phải dùng parseClaimsJws để xác minh chữ ký
                .parseClaimsJws(token)
                .getBody();//Lấy ra Claims (dữ liệu)
    }

    public String extractEmail(String token){
        return extractClaims(token).getSubject();
    }

    public Long extractUserId(String token){
        return extractClaims(token).get("userId", Long.class);
    }

    public String extractRole(String token) {
        return extractClaims(token).get("role", String.class);
    }

    public boolean isTokenValid(String token){
        try{
            return !extractClaims(token).getExpiration().before(new Date());
        }
        catch (Exception e){
            return false;
        }
    }

}
