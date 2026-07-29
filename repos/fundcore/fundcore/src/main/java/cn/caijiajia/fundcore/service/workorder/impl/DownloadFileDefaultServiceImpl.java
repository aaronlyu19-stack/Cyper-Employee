package cn.caijiajia.fundcore.service.workorder.impl;

import cn.caijiajia.fundcore.bo.workorder.DownloadFileGwResp;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.workorder.IWorkOrderDownloadFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class DownloadFileDefaultServiceImpl implements IWorkOrderDownloadFileService {
    @Override
    public DownloadFileGwResp downloadFile(String channel, String  channelWorkOrderNo, String channelFileInfo) {
        // 未配置资方专属附件下载实现时走兜底逻辑，明确返回失败响应，避免调用方 NPE
        log.warn("资方未配置工单附件下载实现, channel:{}, channelWorkOrderNo:{}", channel, channelWorkOrderNo);
        return DownloadFileGwResp.builder()
                .status(StatusEnum.FAIL)
                .retMsg("资方未配置工单附件下载实现: " + channel)
                .build();
    }
}
