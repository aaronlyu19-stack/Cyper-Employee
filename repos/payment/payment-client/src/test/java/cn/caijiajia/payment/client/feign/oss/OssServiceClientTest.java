package cn.caijiajia.payment.client.feign.oss;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.payment.client.wrapper.oss.FileUploadRequest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class OssServiceClientTest {
    @InjectMocks
    private OssServiceClient ossServiceClient;
    @Mock
    private S3Service s3Service;

    @Test
    public void testFileUpload() {
        // Setup
        final FileUploadRequest req = new FileUploadRequest("bucketName", "folderName", "keyName", new ByteArrayInputStream("content".getBytes()), "contentType");
        when(s3Service.uploadFileWithReturnAddress(eq("bucketName"), eq("folderName"), eq("keyName"), any(InputStream.class), eq("contentType"))).thenReturn("result");

        // Run the test
        final String result = ossServiceClient.fileUpload(req);

        Assert.assertEquals("result", result);
    }
}