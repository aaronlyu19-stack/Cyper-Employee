package cn.caijiajia.fundcore.service.workorder.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.workorder.DownloadFileGwResp;
import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.workorder.IWorkOrderDownloadFileService;
import cn.caijiajia.fundcore.util.ZipUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@SupportBank(value = BankEnum.ZXBANK, supportBanks = {BankEnum.ZXBANK})
public class DownloadFileByApiServiceImpl implements IWorkOrderDownloadFileService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private Configs configs;

    @Override
    public DownloadFileGwResp downloadFile(String channel, String  channelWorkOrderNo, String channelFileInfo) {
        Map<String,Object> param = new HashMap<>();
        param.put("channel",channel);
        param.put("channelWorkOrderNo", channelWorkOrderNo);
        param.put("channelFileInfo", channelFileInfo);
        DownloadFileGwResp downloadFileGwResp = fundGatewayAdaptor.sendMsg(channel, TransCodeEnum.WORK_ORDER_FILE_DOWNLOAD, JSONObject.toJSONString(param), DownloadFileGwResp.class);
        if (StatusEnum.SUCCESS.equals(downloadFileGwResp.getStatus()) && BankEnum.ZXBANK.toString().equals(channel)) {
            handleZXBankFiles(channel, channelWorkOrderNo, downloadFileGwResp);
        }
        return downloadFileGwResp;
    }

    /**
     * 处理振兴银行文件，需要解压缩文件
     * @param downloadFileGwResp
     */
    private void handleZXBankFiles(String channel,String channelWorkOrderNo, DownloadFileGwResp downloadFileGwResp) {
        HandleResultReq.FileInfo fileInfo = downloadFileGwResp.getFileList().get(0);
        String password = getZXBankZipKey(channel);
        InputStream inputStream = s3Service.downloadFile(fileInfo.getBucketName(), fileInfo.getFolderName() + "/" + fileInfo.getFileName());
        List<HandleResultReq.FileInfo> decompressFileList = new ArrayList<>();
        String tempDir = System.getProperty("java.io.tmpdir") + File.separator + "zxbank_decompress_" + UUID.randomUUID();
        File tempDirFile = new File(tempDir);
        try {
            if (!tempDirFile.exists()) {
                tempDirFile.mkdirs();
            }
            List<File> decompress = ZipUtils.decompress(inputStream, tempDir, password);
            for (File file : decompress) {
                s3Service.uploadFile(bucketName, "WORK_ORDER_" + channel + "/" + channelWorkOrderNo, file);
                HandleResultReq.FileInfo newFileInfo = new HandleResultReq.FileInfo();
                newFileInfo.setBucketName(bucketName);
                newFileInfo.setFolderName("WORK_ORDER_" + channel + "/" + channelWorkOrderNo);
                newFileInfo.setFileName(file.getName());
                newFileInfo.setOriginalFileName(file.getName());
                decompressFileList.add(newFileInfo);
            }
            downloadFileGwResp.setFileList(decompressFileList);
        } catch (Exception e) {
            log.error("振兴银行处理文件失败：", e);
        } finally {
            deleteDirectory(tempDirFile);
            log.info("临时目录清理完成: {}", tempDir);
        }
    }

    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }

    /**
     * 转换渠道分类
     * @param channel
     * @return
     */
    private String getZXBankZipKey(String channel) {
        Map<String, Map<String, Map<String, Object>>> workOrderConfig = configs.getWorkOrderConfig();
        Map<String, Map<String, Object>> customerToFundcore = workOrderConfig.get("fundcore_to_customer");
        Map<String, Object> channelConfig = customerToFundcore.get(channel);
        return channelConfig.get("zip_key").toString();
    }
}
