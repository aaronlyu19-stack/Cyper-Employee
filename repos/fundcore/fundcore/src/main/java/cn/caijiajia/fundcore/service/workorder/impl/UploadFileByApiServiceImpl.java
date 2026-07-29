package cn.caijiajia.fundcore.service.workorder.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.bo.workorder.UploadFileGwResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.workorder.IWorkOrderUploadFileService;
import cn.caijiajia.fundcore.util.ZipUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@SupportBank(value = BankEnum.ZXBANK, supportBanks = {BankEnum.ZXBANK})
public class UploadFileByApiServiceImpl implements IWorkOrderUploadFileService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private Configs configs;

    @Override
    public UploadFileGwResp uploadFile(String channel, String  channelWorkOrderNo, List<HandleResultReq.FileInfo> files) {
        Map<String,Object> param = new HashMap<>();
        param.put("channelWorkOrderNo", channelWorkOrderNo);
        if (BankEnum.ZXBANK.toString().equals(channel)) {
            handleZxBankFiles(channel, channelWorkOrderNo, files);
            param.put("files", files);
        } else {
            param.put("files", files);
        }
        return fundGatewayAdaptor.sendMsg(channel, TransCodeEnum.WORK_ORDER_FILE_UPLOAD, JSONObject.toJSONString(param), UploadFileGwResp.class);
    }

    /**
     * 处理振兴银行，压缩上传到S3
     * @param files 文件列表
     */
    private void handleZxBankFiles(String channel, String channelWorkOrderNo,List<HandleResultReq.FileInfo> files) {
        List<File> sourceFileList = new ArrayList<>();
        String tempDir = System.getProperty("java.io.tmpdir") + File.separator + "zxbank_" + UUID.randomUUID();
        File tempDirFile = new File(tempDir);
        File fileSubDir = new File(tempDir, "file");
        String zipFilePath = null;
        
        try {
            if (!tempDirFile.exists()) {
                tempDirFile.mkdirs();
            }
            if (!fileSubDir.exists()) {
                fileSubDir.mkdirs();
            }

            for (HandleResultReq.FileInfo fileInfo : files) {
                InputStream inputStream = null;
                FileOutputStream fos = null;
                try {
                    inputStream = s3Service.downloadFile(fileInfo.getBucketName(), fileInfo.getFolderName(), fileInfo.getFileName());
                    if (inputStream == null) {
                        log.warn("下载文件返回空流，bucketName={}, folderName={}, fileName={}", bucketName, fileInfo.getFolderName(), fileInfo.getFileName());
                        continue;
                    }

                    File tempFile = new File(fileSubDir, fileInfo.getFileName());
                    fos = new FileOutputStream(tempFile);
                    IOUtils.copy(inputStream, fos);
                    sourceFileList.add(tempFile);
                    log.info("文件下载到本地临时目录成功: {}", tempFile.getAbsolutePath());
                } catch (Exception e) {
                    log.error("下载文件失败，bucketName={}, folderName={}, fileName={}", fileInfo.getBucketName(), fileInfo.getFolderName(), fileInfo.getFileName(), e);
                } finally {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Exception e) {
                            log.error("关闭输入流失败", e);
                        }
                    }
                    if (fos != null) {
                        try {
                            fos.close();
                        } catch (Exception e) {
                            log.error("关闭输出流失败", e);
                        }
                    }
                }
            }

            if (sourceFileList.isEmpty()) {
                log.warn("没有下载到任何文件，跳过压缩上传");
                return;
            }

            zipFilePath = tempDir + File.separator + "zxbank_files_" + channelWorkOrderNo + "_" + System.currentTimeMillis() + ".zip";
            String password = getZXBankZipKey();
            List<File> filesToCompress = new ArrayList<>();
            filesToCompress.add(fileSubDir);
            ZipUtils.compress(filesToCompress, zipFilePath, password);
            log.info("文件压缩成功: {}, 共压缩{}个文件", zipFilePath, sourceFileList.size());

            File zipFile = new File(zipFilePath);
            String s3Key = "WORK_ORDER_" + channel + "/" + channelWorkOrderNo + "/" + zipFile.getName();
            s3Service.uploadFile(bucketName, s3Key, zipFile);
            log.info("ZIP文件上传到S3成功: bucket={}, key={}", bucketName, s3Key);
            HandleResultReq.FileInfo newFile = new HandleResultReq.FileInfo(bucketName, "WORK_ORDER_" + channel + "/" + channelWorkOrderNo, zipFile.getName(),null, null);
            files.clear();
            files.add(newFile);
        } catch (Exception e) {
            log.error("处理振兴银行文件失败", e);
            throw new RuntimeException("处理振兴银行文件失败: " + e.getMessage(), e);
        } finally {
            for (File file : sourceFileList) {
                if (file.exists()) {
                    file.delete();
                }
            }
            if (zipFilePath != null) {
                File zipFile = new File(zipFilePath);
                if (zipFile.exists()) {
                    zipFile.delete();
                }
            }
            if (tempDirFile.exists()) {
                tempDirFile.delete();
            }
            log.info("临时文件清理完成");
        }
    }

    private String getZXBankZipKey() {
        Map<String, Map<String, Map<String, Object>>> workOrderConfig = configs.getWorkOrderConfig();
        Map<String, Map<String, Object>> customerToFundcore = workOrderConfig.get("fundcore_to_customer");
        Map<String, Object> channelConfig = customerToFundcore.get(BankEnum.ZXBANK.toString());
        return channelConfig.get("zip_key").toString();
    }
}
