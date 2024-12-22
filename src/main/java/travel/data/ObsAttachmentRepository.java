package travel.data;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import travel.obs.ObsClient;
import travel.service.InvitationException;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ObsAttachmentRepository implements AttachmentRepository {
    private final ObsClient client;

    @Override
    public String upload(InputStream stream) {
        var uuid = UUID.randomUUID().toString().replaceAll("-", "");

        try {
            client.put(uuid, stream.readAllBytes());
        } catch (Exception e) {
            throw new InvitationException("Failed to upload attachment: %s", e.getMessage());
        }

        return uuid;
    }

    @Override
    public InputStream download(String file) {
        try {
            var bytes = client.get(file);
            return new ByteArrayInputStream(bytes);
        } catch (Exception e) {
            throw new InvitationException("Failed to download attachment: %s", e.getMessage());
        }
    }
}