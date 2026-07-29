package cn.caijiajia.fundcore.service.workorder;

import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.bo.workorder.UploadFileGwResp;

import java.util.List;

public interface IWorkOrderUploadFileService {

    /**
     * 上传附件到资方
     *
     * @param channel
     * @param files
     * @return
     */
    UploadFileGwResp uploadFile(String channel, String channelWorkOrderNo, List<HandleResultReq.FileInfo> files);

    /**
     * 按需为单个附件元信息重新签发下载链接。
     * url 受预签名时效约束，落库会过期，故查询/回传时按需重签，不持久化。
     */
    default String generateDownloadUrl(HandleResultReq.FileInfo file) {
        return null;
    }
}
