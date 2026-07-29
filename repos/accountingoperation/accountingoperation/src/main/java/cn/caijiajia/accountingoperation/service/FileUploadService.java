package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class FileUploadService {
    @Value("${aws.s3.bucketName.loan}")
    private String bucketName;

    @Autowired
    private S3Service s3Service;

    public String upload(String fileId, String folder, MultipartFile file) {
        try {
            return this.s3Service.uploadFileWithReturnAddress(this.bucketName, folder, fileId,
                    file.getInputStream(), file.getContentType());
        } catch (IOException ex) {
            log.warn("文件上传失败:{}", file.getOriginalFilename());
            throw new CjjClientException(ex);
        }
    }

    public InputStream download(String fileId, String folder) {
        return this.s3Service.downloadFile(this.bucketName, folder, fileId);
    }

    public InputStream download(String fileId) {
        return this.s3Service.downloadFile(this.bucketName, fileId);
    }
}
