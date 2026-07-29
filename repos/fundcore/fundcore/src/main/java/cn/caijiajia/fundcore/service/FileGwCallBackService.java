package cn.caijiajia.fundcore.service;


import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import org.springframework.core.Ordered;

public interface FileGwCallBackService  extends Ordered {
     Boolean canProcess(FileGwNotifyReq fileGwNotifyReq);
     RespCode service(FileGwNotifyReq fileGwNotifyReq);

     default int getOrder(){
          return HIGHEST_PRECEDENCE;
     };

}
