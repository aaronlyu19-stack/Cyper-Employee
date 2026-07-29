package cn.caijiajia.fundcore.service.recon.download;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.bo.fundgw.GuomintrustAccountFileDownloadResult;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 国民信托通联对账文件下载
 */
@Slf4j
@Service
public class GuomintrustAccountFileDownloadService {

    private static final String BANK = BankEnum.GUOMINTRUST.name();
    private static final String REQUEST_TRADE_DATE = "tradeDate";
    private static final String FILE_CONTENT_TYPE = "text/plain";
    private static final String DETAIL_FILE_PREFIX = "PDS";
    private static final String RECON_FILE_PATH = String.format(ReconciliationConstant.RECONCILIATION_PATH, BANK)
            + "/" + ReconciliationConstant.TYPE_REPAY + "/%s";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    public String download(String tradeDate) {
        JSONObject req = new JSONObject();
        req.put(REQUEST_TRADE_DATE, tradeDate);
        GuomintrustAccountFileDownloadResult result = fundGatewayAdaptor.sendMsg(BANK,
                TransCodeEnum.ACCOUNT_FILE_DOWNLOAD, req.toJSONString(), GuomintrustAccountFileDownloadResult.class);
        if (result == null || !StatusEnum.SUCCESS.equals(result.getStatus()) || StringUtils.isBlank(result.getZipAcctPkg())) {
            throw new IllegalStateException(String.format("国民信托对账文件下载失败, tradeDate=%s, result=%s", tradeDate, result));
        }

        ReconFilePayload payload = extractReconFile(result.getZipAcctPkg());
        String filePath = String.format(RECON_FILE_PATH, tradeDate);
        try (InputStream inputStream = new ByteArrayInputStream(payload.getContent())) {
            boolean uploadResult = s3Service.uploadFile(bucketName, filePath, inputStream, FILE_CONTENT_TYPE);
            if (!uploadResult) {
                throw new IllegalStateException(String.format("国民信托对账文件上传S3失败, tradeDate=%s, path=%s", tradeDate, filePath));
            }
        } catch (Exception e) {
            throw new IllegalStateException(String.format("国民信托对账文件上传异常, tradeDate=%s", tradeDate), e);
        }
        log.info("国民信托对账文件下载成功, tradeDate={}, sourceFileName={}, s3Path={}", tradeDate, payload.getFileName(), filePath);
        return filePath;
    }

    private ReconFilePayload extractReconFile(String zipAcctPkg) {
        byte[] zipBytes;
        try {
            zipBytes = Base64.getDecoder().decode(zipAcctPkg);
        } catch (Exception e) {
            throw new IllegalStateException("国民信托对账文件base64解码失败", e);
        }

        String detailName = null;
        byte[] detailContent = null;

        try (ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                IOUtils.copy(zipInputStream, outputStream);
                byte[] content = outputStream.toByteArray();
                log.info("国民信托对账zip entry: name={}, size={}", entry.getName(), content.length);

                if (!StringUtils.startsWithIgnoreCase(entry.getName(), DETAIL_FILE_PREFIX)) {
                    continue;
                }
                if (detailContent == null || content.length > detailContent.length) {
                    detailName = entry.getName();
                    detailContent = content;
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("国民信托对账文件解压失败", e);
        }

        if (detailContent == null || detailContent.length == 0) {
            throw new IllegalStateException("国民信托对账文件压缩包未找到有效明细");
        }
        return new ReconFilePayload(detailName, detailContent);
    }

    @Getter
    @AllArgsConstructor
    private static class ReconFilePayload {
        private final String fileName;
        private final byte[] content;
    }
}
