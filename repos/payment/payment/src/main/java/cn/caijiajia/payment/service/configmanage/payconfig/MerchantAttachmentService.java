package cn.caijiajia.payment.service.configmanage.payconfig;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.kms.starter.SecretKeyClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import com.amazonaws.util.IOUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Created by zengxiaojie on 2019/6/26.
 */
@Service
@Slf4j
public class MerchantAttachmentService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    /**
     * S3 文件上传服务
     */
    @Autowired
    private S3Service s3Service;

    @Autowired
    private IPayChannelRepository payChannelRepository;

    private static final String BUCKET = "bucket";

    private static final String UPLOAD_PATH = "uploadPath";

    @Autowired
    private SecretKeyClient secretKeyClient;

    public Map<String, Object> uploadAttachment(MultipartFile file, String payChannel, String fileKeyName) {

        // 参数校验
        if (file == null) {
            throw new CjjClientException(ErrorResponseConstants.UPLOAD_FAILED_EMPTY_FILE_CODE,
                    ErrorResponseConstants.UPLOAD_FAILED_EMPTY_FILE_MSG);
        }

        Map<String, String> uploadInfo = Maps.newHashMap();
        // 根据渠道code查询上传文件路径信息
        PayChannelInfo payChannelInfo = payChannelRepository.safetyGetOne(PayChannelEnum.valueOf(payChannel));
        PAY_LOG.info(String.format("payChannel %s config info is %s", payChannel, JSON.toJSONString(payChannelInfo)));
        payChannelInfo.getCustomizedArgs().forEach((key, value) -> {
            if (fileKeyName.equals(key)) {
                uploadInfo.put(BUCKET, ((FileModule) value.getModule()).getRemoteBucket());
                uploadInfo.put(UPLOAD_PATH, ((FileModule) value.getModule()).getRemotePath());
            }
        });

        PAY_LOG.info(String.format("uploadInfo info is %s", JSON.toJSONString(uploadInfo)));

        if (uploadInfo.values().isEmpty() || uploadInfo.values().size() < 2) {
            throw new CjjClientException(ErrorResponseConstants.UPLOAD_FAILED_EMPTY_FOLDER_CODE,
                    ErrorResponseConstants.UPLOAD_FAILED_EMPTY_FOLDER_MSG);
        }

        Map<String, Object> resultMap = Maps.newHashMap();
        try {

            // 将附件文件保存到 S3
            boolean result = s3Service.uploadFile(uploadInfo.get(BUCKET), uploadInfo.get(UPLOAD_PATH), file.getOriginalFilename(), file.getInputStream(), file.getContentType());

            if (!result) {
                throw new CjjClientException(ErrorResponseConstants.UPLOAD_FAILED_EMPTY_FOLDER_CODE,
                        ErrorResponseConstants.UPLOAD_FAILED_EMPTY_FOLDER_MSG);
            }

            // 将文件使用kms加密，将加密后的文件存放到s3上
            byte[] bytes = IOUtils.toByteArray(file.getInputStream());
            String fileStr = Base64Utils.encodeToString(bytes);
            // 文件加密
            String encryptFileStr = secretKeyClient.encrypt(PaymentConstants.KMS_ENCRYPT_CODE, fileStr, null);
            InputStream encryptFileInput = new ByteArrayInputStream(Base64Utils.decodeFromString(encryptFileStr));
            String encryptFileName = StringUtils.join(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX, file.getOriginalFilename());
            boolean encryptUploadResult = s3Service.uploadFile(uploadInfo.get(BUCKET), uploadInfo.get(UPLOAD_PATH), encryptFileName, encryptFileInput, file.getContentType());
            if (!encryptUploadResult) {
                // 上传加密文件失败
                log.error("MerchantAttachmentService uploadAttachment upload encryptFile failed");
            }

            String fileName = file.getOriginalFilename();
            if (StringUtils.isBlank(fileName)) {
                fileName = file.getName();
            }

            resultMap.put("resultMsg", "文件上传成功");
            resultMap.put("fileName", fileName);

        } catch (IOException ioException) {
            throw new CjjServerException(ioException);
        }

        return resultMap;
    }
}
