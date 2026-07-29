package cn.caijiajia.fundcore.service.workorder;

import cn.caijiajia.fundcore.bo.workorder.DownloadFileGwResp;
import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import com.alibaba.fastjson.JSONObject;

import java.util.List;
import java.util.Map;

public interface IWorkOrderDownloadFileService {

    /**
     * 下载资方工单附件
     *
     * @param type
     * @param exts
     * @return
     */
    DownloadFileGwResp downloadFile(String channel, String  channelWorkOrderNo, String channelFileInfo);
}
