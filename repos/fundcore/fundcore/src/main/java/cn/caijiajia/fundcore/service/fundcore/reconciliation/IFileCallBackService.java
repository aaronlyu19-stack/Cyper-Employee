package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;

/**
 * Created by zhanghao on 2019/7/26.
 */
public interface IFileCallBackService {

    String getInterfaceId();

    RespCode execute(FileGwNotifyReq fileGwNotifyReq);
}
