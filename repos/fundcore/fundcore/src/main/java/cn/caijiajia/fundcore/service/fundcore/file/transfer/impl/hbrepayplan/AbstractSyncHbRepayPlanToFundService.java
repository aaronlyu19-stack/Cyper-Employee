package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.hbrepayplan;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.config.FileTransferConfig;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@Slf4j
@Component
public abstract class AbstractSyncHbRepayPlanToFundService extends FileGenAndTransferFlowService {

    @Autowired
    private FileTransferConfigs fileTransferConfigs;

    @Autowired
    private S3Service s3Service;

    public static String FILE_LEND_TYPE = "lend";
    public static String FILE_REPAY_TYPE = "repay";

    public List<String> parseFile(String bank, String fileType, String batchNo) {
        Map<String, FileTransferConfig.OssFileConfig> ossFileConfigMap = fileTransferConfigs.getOssFileConfig().get(bank);
        FileTransferConfig.OssFileConfig ossFileConfig = ossFileConfigMap.get(fileType);

        String bucketName = ossFileConfig.getBucketName();
        String ossPath = ossFileConfig.getOssPath();
        if (bucketName.contains("bigdata")) {
            AliyunVaultContext.setAccount("bigdata");
        }
        log.info("开始解析对客还款计划batchNo:{}, bucketName:{}, ossPath:{}, ", batchNo, bucketName, ossPath);

        ObjectListing listing = s3Service.listObjects(ossFileConfig.getBucketName(), ossFileConfig.getOssPath());
        if (listing.getObjectSummaries().isEmpty()) {
            log.info("对客还款计划目录文件为空，bucketName {},ossPatch {} ", bucketName, ossPath);
            return null;
        }

        // 可能会存在多个文件
        try {
            List<String> fileRecord = new ArrayList<>();
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try {
                    log.info("开始下载OSS桶,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    String fileStr = findFileStr(bucketName, ossObjectSummary.getKey());
                    List<String> list = parseBatchFile(fileType,fileStr, batchNo);
                    log.info("通过桶解析下载解析后的文件是:{}",  JSONObject.toJSONString(list));
                    if (!CollectionUtils.isEmpty(list)) {
                        fileRecord.addAll(list);
                    }
                } catch (Exception e) {
                    log.warn("通过桶下载解析文件异常", e);
                }
            }
            return fileRecord;
        } catch (Exception e) {
            log.warn("通过桶下载解析文件异常", e);
        } finally {
            if (bucketName.contains("bigdata")) {
                AliyunVaultContext.removeAccount();
            }
        }

        return null;
    }

    private String findFileStr(String bucketName, String key) throws IOException {
        try (InputStream in = s3Service.downloadFile(bucketName, key);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(CommonConstant.LINE_SEPERATOR);
            }
            return sb.toString();
        } catch (Exception e) {
           throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
        }
    }

    private List<String> parseBatchFile(String fileType, String fileStr, String inputBatchNo) {
        if (Strings.isNullOrEmpty(fileStr)) {
            log.info("解析下载的文件为空");
            return new ArrayList<>();
        }
        log.info("下载的还款计划变更文件为{}", fileStr);
        Scanner in = null;
        try {
            List<String> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                String[] dataStr = str.split(",");
                JSONObject batchFile = new JSONObject();

                // 订单号
                batchFile.put("orderNo", dataStr[0]);
                // 产品编码
                batchFile.put("productCode", dataStr[1]);
                // 总期数
                batchFile.put("totalStage", dataStr[2]);
                // 总本金
                batchFile.put("totalPrincipal", dataStr[3]);
                // 起息日
                batchFile.put("interestDate", dataStr[4]);
                // 期数
                batchFile.put("stage", dataStr[5]);
                // 应还款日
                batchFile.put("repayDate", dataStr[6]);

                // 应还本金
                batchFile.put("duePrincipal", dataStr[7]);

                // 应还利息
                batchFile.put("dueInterest", dataStr[8]);
                // 应还担保费
                batchFile.put("dueWarrantyFee", dataStr[9]);
                // 应还提前结清手续费
                batchFile.put("dueEarlyClearFee", dataStr[10]);
                // 应还罚息
                batchFile.put("duePenaltyInterest", dataStr[11]);
                // 应还滞纳金
                batchFile.put("dueLateFee", dataStr[12]);
                // 已还本金
                batchFile.put("repaidPrincipal", dataStr[13]);
                // 已还利息
                batchFile.put("repaidInterest", dataStr[14]);
                // 已还担保费
                batchFile.put("repaidWarrantyFee", dataStr[15]);
                // 已还提前结清手续费
                batchFile.put("repaidEarlyClearFee", dataStr[16]);
                // 已还罚息
                batchFile.put("repaidPenaltyInterest", dataStr[17]);
                // 已还滞纳金
                batchFile.put("repaidLateFee", dataStr[18]);
                // 分期是否结清
                batchFile.put("stageAlreadyClear", dataStr[19]);

                // 分期结清日期
                batchFile.put("stageClearDate", dataStr[20]);

                // 订单是否提前结清
                batchFile.put("orderAlreadyClear", dataStr[21]);

                // 提前结清对应期数
                batchFile.put("earlyStages", dataStr[22]);

                if (FILE_REPAY_TYPE.equals(fileType)) {
                    // 还款计划是否变更
                    batchFile.put("repayPlanIsModify", dataStr[23]);
                }

                String batchNo = dataStr[dataStr.length - 1];
                if (inputBatchNo.equals(batchNo)) {
                    list.add(JSONObject.toJSONString(batchFile));
                }
            }

            return list;
        } catch (Exception e) {
            log.warn("还呗对客还款计划文件解析失败:", e);
            throw new cn.caijiajia.framework.exceptions.CjjServerException(ErrorResponse.FILE_ERR_CODE,
                    ErrorResponse.FILE_ERR_MSG);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }
}
