package travel.obs;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Getter
@RequiredArgsConstructor
public class ObsClient {
    private final String bucket;

    private <T> T process(String uri, String httpMethod, String contentType, String resource, Class<T> clazz, Object body) throws Exception {
        resource = String.format("/%s/%s", bucket, resource);
        var date = LocalDateTime.now().atOffset(ZoneOffset.ofHours(8)).format(DateTimeFormatter.RFC_1123_DATE_TIME);
        var authorization = Signature.sign(httpMethod, contentType, resource);

        var client = RestClient.builder()
                .defaultHeader("Date", date)
                .defaultHeader("Host", "cn-north-4.myhuaweicloud.com")
                .defaultHeader("Authorization", authorization)
                .baseUrl(String.format("https://%s.obs.cn-north-4.myhuaweicloud.com", bucket))
                .build();

        var spec = switch (httpMethod) {
            case "GET" -> client.get().uri(uri);
            case "PUT" -> client.put().uri(uri).body(body);
            default -> throw new IllegalStateException("Unexpected value: " + httpMethod);
        };

        var response = spec
                .retrieve()
                .toEntity(clazz);

        if (response.getStatusCode() != HttpStatus.OK) {
            throw new RuntimeException("bad status code: " + response.getStatusCode());
        }

        return response.getBody();
    }

    public void put(String file, byte[] bytes) throws Exception {
        process("/" + file, "PUT", MediaType.APPLICATION_OCTET_STREAM_VALUE, file, Void.class, bytes);
    }

    public byte[] get(String file) throws Exception {
        return process("/" + file, "GET", "", file, byte[].class, null);
    }


}