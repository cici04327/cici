package travel.obs;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

public class Signature {
    private static final String ak = "OH8R8JZHUVHYUXYA94EF";
    private static final String sk = "moeyYifbogri7OnnGX8akwKkoSHHpcefgIDHrZDb";

    private static final String SIGN_SEP = "\n";
    private static final String DEFAULT_ENCODING = "UTF-8";

    // 使用访问密钥SK计算HmacSHA1值
    public static String hmacSha1(String input) throws NoSuchAlgorithmException, InvalidKeyException, UnsupportedEncodingException {
        SecretKeySpec signingKey = new SecretKeySpec(sk.getBytes(DEFAULT_ENCODING), "HmacSHA1");
        // 获取Mac实例，并通过getInstance方法指定使用HMAC-SHA1算法
        Mac mac = Mac.getInstance("HmacSHA1");
        // 使用访问密钥SK初始化Mac对象
        mac.init(signingKey);
        return Base64.getEncoder().encodeToString(mac.doFinal(input.getBytes(DEFAULT_ENCODING)));
    }

    public static String sign(String httpMethod, String contentType, String resource) throws Exception {
        var date = LocalDateTime.now()
                .atOffset(ZoneOffset.ofHours(8))
                .format(DateTimeFormatter.RFC_1123_DATE_TIME);

        var stringToSign = httpMethod + SIGN_SEP +
                SIGN_SEP +
                contentType + SIGN_SEP +
                date + SIGN_SEP +
                resource;

        return String.format("OBS %s:%s", ak, hmacSha1(stringToSign));
    }
}
