package cn.caijiajia.fundcore.service;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import org.springframework.stereotype.Service;

@Service
public class DefaultGwCallBackService implements FileGwCallBackService {
    @Override
    public Boolean canProcess(FileGwNotifyReq fileGwNotifyReq) {
        return true;
    }
    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {

        return RespCode.SUCCESS;
    }

    @Override
    public int getOrder() {
        return LOWEST_PRECEDENCE;
    }
}
