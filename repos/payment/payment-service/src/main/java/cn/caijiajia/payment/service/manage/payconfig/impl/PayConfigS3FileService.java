package cn.caijiajia.payment.service.manage.payconfig.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.manage.s3file.S3FilePath;
import cn.caijiajia.payment.domain.bo.manage.s3file.S3FileProperty;
import cn.caijiajia.payment.service.common.kms.KmsService;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author liMingLiang
 * @date 2019-06-19
 */
@Slf4j
@Service
public class PayConfigS3FileService {

    private static final PayLog PAY_LOG = PayLog.of(log);
    private final ConcurrentMap<String, S3FileProperty> fileFlagMap = new ConcurrentHashMap<>();

    @Autowired
    private S3Service s3Service;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private KmsService kmsService;

    public void downloadFile(S3FilePath path) {
        validator.validate(path);
        if (expire(path)) {
            doDownloadFile(path);
            putProperty(path);
        }
    }

    public void downloadFileFromKms(S3FilePath path) {

        log.info("Kms cert fileLoader baseLoadKeyFile kms S3FilePath={}", JSONObject.toJSONString(path));
        validator.validate(path);
        if (expire(path)) {
            // 加密文件名称
            if (!StringUtils.isBlank(path.getFileName())
                    && !path.getFileName().startsWith(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)) {
                String encryptFileName = StringUtils.join(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX, path.getFileName());
                path.setFileName(encryptFileName);
            }
            // 下载密文文件，并将密文文件解密放到指定目录下
            kmsService.downloadKmsDecryptFile(path);
            putProperty(path);
        }
    }

    private boolean expire(S3FilePath path) {
        S3FileProperty fileProperty = getProperty(path);
        return fileProperty.getEdition() != path.getFileEdition();
    }

    private void putProperty(S3FilePath path) {
        fileFlagMap.put(path.key(), S3FileProperty.create(path.getFileEdition()));
    }

    private S3FileProperty getProperty(S3FilePath path) {
        S3FileProperty property = fileFlagMap.putIfAbsent(path.key(), S3FileProperty.create(-1));
        if (property == null) {
            return fileFlagMap.get(path.key());
        }
        return property;
    }

    private void doDownloadFile(S3FilePath path) {
        createDirectory(path);
        String s3Bucket = path.getBucket();
        Path localPath = Paths.get(path.getLocalPath().toString(), path.getFileName());
        Path s3Path = Paths.get(path.getPath().toString(), path.getFileName());
        try (InputStream is = s3Service.downloadFile(s3Bucket, s3Path.toString())) {
            Files.copy(is, localPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            PAY_LOG.error(e, LogPayLoad.of(ErrorRspCodeEnum.BIZCODE_MGR_PAY_FILE_DOWNLOAD_ERROR.getMsg(), path));
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_PAY_FILE_DOWNLOAD_ERROR, JSON.toJSONString(path), e);
        } catch (Exception e) {
            PAY_LOG.error(e, LogPayLoad.of(ErrorRspCodeEnum.BIZCODE_MGR_PAY_FILE_DOWNLOAD_ERROR.getMsg(), path));
            throw e;
        }
    }

    private void createDirectory(S3FilePath path) {
        File localFile = path.getLocalPath().toFile();
        if (!localFile.exists()) {
            boolean success = localFile.mkdirs();
            if (!success) {
                PAY_LOG.warn(null, ErrorRspCodeEnum.BIZCODE_MGR_FILE_DIR_CREATE_EXCEPTION.getMsg() + ": " + JSON.toJSONString(path));
            }
        }
    }
}
