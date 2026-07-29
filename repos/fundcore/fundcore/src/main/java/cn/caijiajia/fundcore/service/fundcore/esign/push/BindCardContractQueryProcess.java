package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractInfoQueryReqV2;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BindCardContractQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractFeignClient contractFeignClient;

    @Autowired
    private ContractLogService contractLogService;
    private static final String SUCCESS_CODE = "S";
    private static final String SCENE_PERIOD = "BIND_CARD_BANK_B";

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            ContractInfoQueryReqV2 contractInfoQueryReqV2 = this.convertContractInfoQueryReqV2(lendTransBo);
            log.info("BindCardContractQueryProcess协议查询处理中,{}", JSONObject.toJSONString(contractInfoQueryReqV2));
            ContractCreatedRespV2 contractCreatedRespV2 = contractFeignClient.querySnapshotsInfo(contractInfoQueryReqV2);
            if (contractCreatedRespV2 != null
                    && contractCreatedRespV2.getSnapshotRespList() != null
                    && !contractCreatedRespV2.getSnapshotRespList().isEmpty()) {
                List<ContractCreatedRespV2.SnapshotResp> snapshotRespList = contractCreatedRespV2.getSnapshotRespList();
                snapshotRespList.forEach(o -> {
                    if (o.getStatus().equals(SUCCESS_CODE) && StringUtils.isNotBlank(o.getContractPath())) {
                        contractLogService.updateSuccessContractLogByEsignInterface(o.getBizSerial(), o.getTemplateCode(), o.getContractPath(), o.getBucketName());
                        lendTransBo.getContractNames().remove(o.getTemplateCode());
                    }
                });
                List<ContractCreatedRespV2.SnapshotResp> failList = snapshotRespList.stream().filter(o -> !(o.getStatus().equals(SUCCESS_CODE) && StringUtils.isNotBlank(o.getContractPath()))).collect(Collectors.toList());
                if (failList != null && !failList.isEmpty()) {
                    log.info("BindCardContractQueryProcess协议部分未生成重新查询,{}", JSONObject.toJSONString(contractCreatedRespV2));
                    return createPausedProcessResult("协议部分未生成重新查询", true);
                }
                log.info("BindCardContractQueryProcess协议查询请求成功,{}", JSONObject.toJSONString(contractCreatedRespV2));
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn("BindCardContractQueryProcess协议查询请求处理异常,{}", e);
        }
        return createPausedProcessResult("协议查询异常重新查询", true);
    }


    private ContractInfoQueryReqV2 convertContractInfoQueryReqV2(LendTransBo lendTransBo){
        ContractInfoQueryReqV2 contractInfoQueryReqV2 = new ContractInfoQueryReqV2();
        contractInfoQueryReqV2.setUid(lendTransBo.getUid());
        contractInfoQueryReqV2.setBizSerial(lendTransBo.getStageOrderNo());
        contractInfoQueryReqV2.setTemplateCodeList(lendTransBo.getContractNames());
        contractInfoQueryReqV2.setScenePeriods(Arrays.asList(SCENE_PERIOD));
        return contractInfoQueryReqV2;
    }
}