package cn.caijiajia.payment.client.feign.oss;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.payment.client.wrapper.oss.FileUploadRequest;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * OSS服务
 *
 * @author: wuqingwu
 * @create: 2025/06/07 15:17
 */
@Component
@Slf4j
public class OssServiceClient {


    @Autowired
    private S3Service s3Service;


    /**
     * 文件上传OSS
     * @param req 请求对象
     * @return 文件url
     */
    public String fileUpload(FileUploadRequest req) {
        try {
            return s3Service.uploadFileWithReturnAddress(req.getBucketName(), req.getFolderName(), req.getKeyName(), req.getInputStream(), req.getContentType());
        }catch (Exception e){
            log.error("文件上传OSS异常:{}",e.getMessage());
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_FILE_UPLOAD_ERROR);
        }
    }

}
