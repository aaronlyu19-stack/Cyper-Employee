package cn.caijiajia.fundcore.service.pipeline.contract;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.EsignSecondSign;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

@Slf4j
public class ContractDownProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private ContractLogService contractLogService;

    @Autowired
    private ESignProducer eSignProducer;

    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;
    
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        List<ContractLog> contractLogs = contractLogService.queryContractLogByOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        for (ContractLog contractLog : contractLogs) {
            if (ESignStateEnum.INIT.name().equals(contractLog.getState())) {
                JSONObject dataJson = new JSONObject();
                dataJson.put("contractType", contractLog.getContractName());
                dataJson.putAll((JSONObject)lendTransBo.getDataJson().get(contractLog.getContractName()));
                dataJson.put("stageOrderNo", lendTransBo.getLendForm().getStageOrderNo());
                ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CONTRACT_DOWN, JSONObject.toJSONString(dataJson), ObtainContractIdResp.class);
                if (obtainContractIdResp != null && StatusEnum.SUCCESS.equals(obtainContractIdResp.getStatus())) {
                    lendTransBo.getDataJson().put(contractLog.getContractName(), obtainContractIdResp.getRespJson());
                    contractLogService.updateSuccessContractLog(lendTransBo.getLendForm().getStageOrderNo(), contractLog.getContractName(), lendTransBo.getDataJson(), contractBucket);
                    eSignProducer.sendEsignSecond(EsignSecondSign.builder().bizSerial(lendTransBo.getLendForm().getStageOrderNo())
                                    .templateCode(contractLog.getContractName()).borrowerUid(lendTransBo.getLendForm().getUid())
                                    .bucketName(contractBucket).filePath((String)obtainContractIdResp.getRespJson().get("s3Path")).build());
                } else {
                    return createPausedProcessResult("下载合同异常");
                }
            }
        }
        return createSuccessProcessResult();
    }
}
