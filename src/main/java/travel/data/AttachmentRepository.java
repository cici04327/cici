package travel.data;


import java.io.InputStream;

public interface AttachmentRepository {
    String upload(InputStream stream);

    InputStream download(String file);
}