package cn.caijiajia.fundcore.service.job.recon;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.fundcore.bo.job.SubLoanFileRecordConvertBO;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.fundcore.constant.CommonConstant.LINE_SEPERATOR;

/**
 * hrbbcflhd 对账文件转换服务
 *
 * @author huchen
 * @date 2025/09/10
 */
@Service
@Slf4j
public class SubLoanFileRecordConvertService {

    @Autowired
    private OssService ossS3Service;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private SubLoanReceiptService subLoanReceiptService;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    private static final String FILE_PATH = "Reconciliation_%s/JOINTBANK/sub/temp/%s/%s";
    private static final String UPLOAD_FILE_PATH = "Reconciliation_%s/standard/JOINTBANK/%s/sub/%s";
    private static final String MATER_ASSET_ID = "masterAssetId";
    private static final String SUB_ASSET_ID = "subAssetId";


    /**
     * 执行任务
     *
     * @param convertBO 转换bo
     */
    public void executeTask(SubLoanFileRecordConvertBO convertBO) {
        String fileAllPath = String.format(FILE_PATH, convertBO.getBank(), convertBO.getType(), convertBO.getExecuteDate());
        if (!checkFileExist(fileAllPath)) {
            log.info("标准对账文件不存在！");
            return;
        }
        // 获取文件内容
        List<String> contentList = convertFileContent(fileAllPath);
        String fileContent = String.join(LINE_SEPERATOR, contentList);
        uploadFile(fileContent, String.format(UPLOAD_FILE_PATH, convertBO.getBank(), convertBO.getType(), convertBO.getExecuteDate()));
    }

    /**
     * 检查文件是否存在
     *
     * @param fileAllPath 文件所有路径
     * @return boolean
     */
    private boolean checkFileExist(String fileAllPath) {
        return s3FileTransferService.isFileExist(fileAllPath);
    }

    /**
     * 构建文件内容
     *
     * @param fileAllPath 文件所有路径
     * @return {@link String }
     */
    private List<String> convertFileContent(String fileAllPath) {
        List<String> fileContent = new ArrayList<>();
        // 获取文件内容
        try (InputStream inputStream = ossS3Service.downloadFile(bucketName, fileAllPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] strings = line.split("\\|");
                    String subLoanNo = strings[3];
                    // todo 循环查询逻辑提取出去
                    SubLoanReceipt subLoanReceipt = subLoanReceiptService.querySubLoanReceiptByReceiptNo(subLoanNo);
                    line = line.replace(MATER_ASSET_ID, subLoanReceipt.getAssetId()).replace(SUB_ASSET_ID, subLoanReceipt.getSubAssetId());
                    fileContent.add(line);
                } catch (Exception e) {
                    log.warn("处理文件内容失败, {}", line, e);
                    throw e;
                }
            }
        } catch (Exception e) {
            log.warn("获取文件内容失败", e);
        }
        return fileContent;
    }

    private void uploadFile(String fileContent, String fileName) {
        // 上传文件流
        if (!s3FileTransferService.uploadStrings(fileName, null, fileContent.trim())) {
            log.warn("上传S3失败");
        }
        log.info("上传文件成功,路径：{}", fileName);
    }
}
