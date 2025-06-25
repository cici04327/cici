// travel/security/TokenService.java
package travel.tests.token;

import org.springframework.stereotype.Service;

@Service
public class TokenService {
    public String generate(Token token) {
        // 模拟返回 JWT 字符串
        return "Bearer dummy-token";
    }
}
