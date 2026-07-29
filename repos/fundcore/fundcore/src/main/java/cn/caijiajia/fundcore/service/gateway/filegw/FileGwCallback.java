package cn.caijiajia.fundcore.service.gateway.filegw;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.filegw.spi.IFileBizProcess;
import cn.caijiajia.fundcore.service.FileGwCallBackService;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.filegwcallback.ZyxjFileGwCallbackBizFlowService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * 文件网关回调服务
 *
 * @Author wangjingyuan
 * @Date 2019-05-29 18:40
 * @Version 1.0
 **/
@Slf4j
@Component
public class FileGwCallback implements IFileBizProcess {

    @Autowired
    private List<FileGwCallBackService> fileGwCallBackService;
    @Autowired
    private Configs configs;
    @Autowired
    private ZyxjFileGwCallbackBizFlowService zyxjFileGwCallbackBizFlowService;
    /**
     * 文件网关回调方法，通知文件地址
     *
     * @param fileGwNotifyReq
     * @return
     */
    @Override
    public RespCode process(FileGwNotifyReq fileGwNotifyReq) {
        log.info("文件网关回调参数:{}", JSONObject.toJSONString(fileGwNotifyReq));
        for (FileGwCallBackService gwCallBackService : fileGwCallBackService) {
            if(gwCallBackService.canProcess(fileGwNotifyReq)){
                return gwCallBackService.service(fileGwNotifyReq);
            }
        }
        return RespCode.SUCCESS;
    }



}
