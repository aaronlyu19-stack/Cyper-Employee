package cn.caijiajia.fundcore.service.workorder.impl;

import cn.caijiajia.filegw.common.req.FileUrlReq;
import cn.caijiajia.filegw.common.resp.FileUrlResp;
import cn.caijiajia.filegw.feignclient.FilegwFeignClient;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.bo.workorder.UploadFileGwResp;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.workorder.IWorkOrderUploadFileService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.collection.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客服工单附件上传 - 中原消金（ZYCFCV6）。
 * 不向资方推送文件内容，而是为每个已在 S3 的附件经 filegw 生成有时效的预签名下载链接，
 * url 写入 FileInfo.extMap，由 {@link cn.caijiajia.fundcore.service.workorder.WorkOrderService#handleResult}
 * 落入 operate_log.operate_info，资方持链接直接下载。
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.ZYCFCV6, supportBanks = {BankEnum.ZYCFCV6})
public class UploadFileByTokenUrlServiceImpl implements IWorkOrderUploadFileService {

    /** 下载链接有效期（小时） */
    private static final int DOWNLOAD_URL_EXPIRE_HOURS = 1;
    /** 单链接最大允许下载次数 */
    private static final int DOWNLOAD_MAX_REQ_NUM = 3;

    @Autowired
    private FilegwFeignClient filegwFeignClient;

    @Override
    public UploadFileGwResp uploadFile(String channel, String channelWorkOrderNo, List<HandleResultReq.FileInfo> files) {
        if (CollectionUtil.isEmpty(files)) {
            return UploadFileGwResp.builder()
                    .status(StatusEnum.SUCCESS)
                    .channelOrderNo(channelWorkOrderNo)
                    .fileList(Collections.emptyList())
                    .build();
        }

        for (HandleResultReq.FileInfo file : files) {
            String url = generateDownloadUrl(file);
            Map<String, Object> extMap = file.getExtMap() == null ? new HashMap<>() : file.getExtMap();
            extMap.put("url", url);
            file.setExtMap(extMap);
        }
        return UploadFileGwResp.builder()
                .status(StatusEnum.SUCCESS)
                .channelOrderNo(channelWorkOrderNo)
                .fileList(files)
                .build();
    }

    @Override
    public String generateDownloadUrl(HandleResultReq.FileInfo file) {
        FileUrlReq fileUrlReq = new FileUrlReq();
        fileUrlReq.setBucket(file.getBucketName());
        fileUrlReq.setFileId(file.getFolderName() + "/" + file.getFileName());
        fileUrlReq.setExpirationTime(DateTime.now().plusHours(DOWNLOAD_URL_EXPIRE_HOURS).toDate());
        fileUrlReq.setInstId(DbKeyThreadlocalStore.getBankThreadLocal());
        fileUrlReq.setMaxReqNum(DOWNLOAD_MAX_REQ_NUM);
        fileUrlReq.setCheckInstSign(false);
        FileUrlResp fileUrlResp = filegwFeignClient.genFileUrl(fileUrlReq);
        return fileUrlResp.getUrl();
    }
}
