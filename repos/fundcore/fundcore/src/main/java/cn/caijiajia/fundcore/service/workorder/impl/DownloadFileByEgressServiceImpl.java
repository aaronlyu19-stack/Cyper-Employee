package cn.caijiajia.fundcore.service.workorder.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.workorder.DownloadFileGwResp;
import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.workorder.IWorkOrderDownloadFileService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 客服工单附件下载 - 直接 HTTP 拉取 fileUrl，host 替换为出口网关后下载并落 OSS。
 * <p>
 * channelFileInfo 期望格式: [{"fileName":"xxx.jpg","fileUrl":"https://host/path"}]
 * 出口网关 host 映射读自 {@link Configs#getWorkOrderConfig()} 的 "egress_gateway_host_map" 配置项
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.ZYCFCV6, supportBanks = {BankEnum.ZYCFCV6})
public class DownloadFileByEgressServiceImpl implements IWorkOrderDownloadFileService {

    private static final String WORK_ORDER_FOLDER_PREFIX = "WORK_ORDER_";

    /**
     * 出口网关 host 映射在 fundcore_work_order_config 下的配置项 key
     */
    private static final String CONFIG_KEY_EGRESS_GATEWAY_HOST_MAP = "egress_gateway_host_map";

    @Autowired
    private Configs configs;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    public DownloadFileGwResp downloadFile(String channel, String channelWorkOrderNo, String channelFileInfo) {
        if (StringUtils.isBlank(channelFileInfo)) {
            return DownloadFileGwResp.builder()
                    .status(StatusEnum.SUCCESS)
                    .channelOrderNo(channelWorkOrderNo)
                    .fileList(Collections.emptyList())
                    .build();
        }

        List<ChannelFileItem> items;
        try {
            items = JSON.parseArray(channelFileInfo, ChannelFileItem.class);
        } catch (Exception e) {
            log.warn("工单号:{} channelFileInfo 解析失败, raw:{}", channelWorkOrderNo, channelFileInfo, e);
            return DownloadFileGwResp.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("channelFileInfo 解析失败")
                    .build();
        }
        if (items == null || items.isEmpty()) {
            return DownloadFileGwResp.builder()
                    .status(StatusEnum.SUCCESS)
                    .channelOrderNo(channelWorkOrderNo)
                    .fileList(Collections.emptyList())
                    .build();
        }

        String folderName = WORK_ORDER_FOLDER_PREFIX + channel + "/" + channelWorkOrderNo;
        List<HandleResultReq.FileInfo> fileList = new ArrayList<>(items.size());
        for (ChannelFileItem item : items) {
            HandleResultReq.FileInfo fileInfo = downloadAndUpload(channel, channelWorkOrderNo, folderName, item);
            if (fileInfo == null) {
                return DownloadFileGwResp.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg("附件下载失败, fileName=" + item.getFileName())
                        .build();
            }
            fileList.add(fileInfo);
        }
        return DownloadFileGwResp.builder()
                .status(StatusEnum.SUCCESS)
                .channelOrderNo(channelWorkOrderNo)
                .fileList(fileList)
                .build();
    }

    private HandleResultReq.FileInfo downloadAndUpload(String channel, String channelWorkOrderNo,
                                                      String folderName, ChannelFileItem item) {
        String originalUrl = item.getFileUrl();
        String fileName = item.getFileName();
        if (StringUtils.isBlank(originalUrl) || StringUtils.isBlank(fileName)) {
            log.warn("工单号:{} 附件 fileUrl 或 fileName 为空, item:{}", channelWorkOrderNo, item);
            return null;
        }

        String downloadUrl = replaceWithEgressGateway(channel, originalUrl);
        if (downloadUrl == null) {
            log.warn("工单号:{} 未匹配到出口网关 host 映射, channel:{}, fileUrl:{}",
                    channelWorkOrderNo, channel, originalUrl);
            return null;
        }

        try (InputStream inputStream = new URL(downloadUrl).openStream()) {
            boolean uploaded = s3Service.uploadFile(bucketName, folderName, fileName, inputStream, null);
            if (!uploaded) {
                log.warn("工单号:{} 附件上传 OSS 失败, fileName:{}", channelWorkOrderNo, fileName);
                return null;
            }
        } catch (Exception e) {
            log.warn("工单号:{} 附件下载或上传异常, fileName:{}, url:{}",
                    channelWorkOrderNo, fileName, downloadUrl, e);
            return null;
        }

        HandleResultReq.FileInfo info = new HandleResultReq.FileInfo();
        info.setBucketName(bucketName);
        info.setFolderName(folderName);
        info.setFileName(fileName);
        info.setOriginalFileName(fileName);
        return info;
    }

    /**
     * 按 channel 取出口网关 host 映射，以 fileUrl.contains(host) 命中后做字符串替换。
     * 未命中返回 null。
     */
    private String replaceWithEgressGateway(String channel, String fileUrl) {
        Map<String, Map<String, Map<String, Object>>> workOrderConfig = configs.getWorkOrderConfig();
        if (workOrderConfig == null || workOrderConfig.isEmpty()) {
            return null;
        }
        Map<String, Map<String, Object>> outer = workOrderConfig.get(CONFIG_KEY_EGRESS_GATEWAY_HOST_MAP);
        if (outer == null || outer.isEmpty()) {
            return null;
        }
        Map<String, Object> hostMap = outer.get(channel);
        if (hostMap == null || hostMap.isEmpty()) {
            return null;
        }
        for (Map.Entry<String, Object> entry : hostMap.entrySet()) {
            String host = entry.getKey();
            String egressHost = entry.getValue() == null ? null : String.valueOf(entry.getValue());
            if (StringUtils.isNotBlank(host) && StringUtils.isNotBlank(egressHost)
                    && fileUrl.contains(host)) {
                return fileUrl.replace(host, egressHost);
            }
        }
        return null;
    }

    /**
     * channelFileInfo 数组元素结构
     */
    @lombok.Data
    public static class ChannelFileItem {
        private String fileName;
        private String fileUrl;
    }
}
