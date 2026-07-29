package cn.caijiajia.payment.service.common.kms;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.kms.starter.SecretKeyClient;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.mgr.MerchantIdInfoBo;
import cn.caijiajia.payment.domain.bo.manage.s3file.S3FilePath;
import cn.caijiajia.tradecommon.tradeutil.Args;
import com.alibaba.fastjson.JSON;
import com.amazonaws.util.Base64;
import com.amazonaws.util.IOUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 对接kms
 *
 * @author GengZhuozhuo
 * @date 2020-10-16
 */
@Slf4j
@Service
public class KmsService {

    @Autowired
    private S3Service s3Service;

    @Autowired
    private SecretKeyClient secretKeyClient;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    public static final String ENCRYPT_STR = "****密文****";

    /**
     * 下载密文文件，并将密文文件解密放到指定目录下
     *
     * @param path
     */
    public void downloadKmsDecryptFile(S3FilePath path) {
        createDirectory(path);

        String s3Bucket = path.getBucket();
        // 加密文件名称
        Path localPath = Paths.get(path.getLocalPath().toString(), path.getFileName());
        Path s3Path = Paths.get(path.getPath().toString(), path.getFileName());
        log.info("从S3服务中下载指定文件, kms path={}", path);
        try (InputStream is = s3Service.downloadFile(s3Bucket, s3Path.toString())) {
            byte[] bytes = IOUtils.toByteArray(is);
            String encryFileStr = Base64.encodeAsString(bytes);
            String decryptFileStr = secretKeyClient.decrypt(encryFileStr, null);
            try (InputStream decryptFileInput = new ByteArrayInputStream(Base64Utils.decodeFromString(decryptFileStr))) {
                Files.copy(decryptFileInput, localPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
                log.error("MerchIdInfoEncryptCleaning kms inner 文件下载异常, path={}", path, e);
            }
        } catch (Exception e) {
            log.error("MerchIdInfoEncryptCleaning kms 文件下载异常, path={}", path, e);
        }
    }

    private void createDirectory(S3FilePath path) {
        File localFile = path.getLocalPath().toFile();
        if (!localFile.exists()) {
            boolean success = localFile.mkdirs();
            if (!success) {
                log.warn(ErrorRspCodeEnum.BIZCODE_MGR_FILE_DIR_CREATE_EXCEPTION.getMsg() + ": " + JSON.toJSONString(path));
            }
        }
    }

    /**
     * payment 敏感字段payment自己加密
     *
     * @param merchantIdInfoBo
     * @return
     */
    public MerchantIdInfoBo selfEncrypt(MerchantIdInfoBo merchantIdInfoBo) {
        Args.notNull(merchantIdInfoBo, "merchantIdInfoBo 不能为null");

        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.USE_KMS_CERT_SWITCH, merchantIdInfoBo.getMerchantId())) {
            // 不在对接kms灰度内
            return merchantIdInfoBo;
        }

        // 上游系统名称对应日志中的 r_e
        String requester = ParameterThreadLocal.getRequester();
        if (paymentConfigs.getMerchIdConfigInfoEncrypt().contains(requester)) {
            if (!MapUtils.isEmpty(merchantIdInfoBo.getMerchantConfigArgs())) {
                // 商户信息敏感字段加密
                merchantIdInfoBo.getMerchantConfigArgs().forEach((k, v) -> {
                    if (PayChannelFieldType.FILE.name().equals(v.getType())) {
                        // 文件类型，文件名称保持原装
                        if (v.getValue().startsWith(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)) {
                            v.setValue(v.getValue().split(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)[1]);
                        }
                    }
                    if (paymentConfigs.getMerchIdConfigInfoEncryptKey().contains(k)) {
                        if (!StringUtils.isBlank(v.getValue())) {
                            v.setValue(ENCRYPT_STR);
                        }
                    }
                });
            }
        }

        return merchantIdInfoBo;
    }
}
