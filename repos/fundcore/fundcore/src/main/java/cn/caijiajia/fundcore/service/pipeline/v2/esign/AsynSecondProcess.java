package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FileDownLoadBo;
import cn.caijiajia.fundcore.bo.common.AsynContractBo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ESignRechargeService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import groovy.util.GroovyScriptEngine;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AsynSecondProcess extends AutoNameProcess<AsynContractBo> {
    @Autowired
    private ESignRechargeService eSignRechargeService;
    @Autowired
    private ESignConfigs eSignConfigs;

    @Override
    protected ProcessResult doProcess(ProcessContext<AsynContractBo> processContext, AsynContractBo asynContractBo) {
        Map<String, EsignConfig.BankEsignInfo> eSignInfos = eSignConfigs.getESignInfos();
        List<FileDownLoadBo> collect = processContext.getRequestParam().getFileDownLoadBos().stream().filter(bo -> {
            EsignConfig.BankEsignInfo bankEsignInfo = eSignInfos.get(bo.getMap());
            if (bankEsignInfo == null) {
                return false;
            } else {
                if (!bankEsignInfo.getNeedRecharge()) {
                    return false;
                } else {
                    bo.setContractCode(bankEsignInfo.getTemplateCode());
                    return true;
                }
            }
        }).collect(Collectors.toList());
        processContext.getRequestParam().setFileDownLoadBos(collect);
        boolean recharge = eSignRechargeService.recharge(processContext.getRequestParam());
        if (!recharge) {
            return pause();
        }
        return next();
    }
}
