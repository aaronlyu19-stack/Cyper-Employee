package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.create.CommonContractCreatedV2Req;
import cn.caijiajia.contract.common.resp.ContractCreatedResp;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractParamService;
import cn.caijiajia.fundcore.service.fundcore.esign.ContractCallService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 资方绑卡协议
 */
@Slf4j
@Service
public class BindCardContractGenerateProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractCallService contractCallService;

    @Autowired
    private ContractLogService contractLogService;

    @Autowired
    private ContractParamService contractParamService;

    private static final String SCENE_PERIOD = "BIND_CARD_BANK_B";
    private static final List<Integer> SUCCESS_CODE = Lists.newArrayList(100, 200);
    private static final int FAIL_CODE = 400;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("BindCardContractGenerateProcess协议生成请求开始处理,{}", JSONObject.toJSONString(lendTransBo));
        try {
            CommonContractCreatedV2Req commonContractCreatedV2Req = this.convertCommonContractCreatedV2Req(lendTransBo);
            log.info("BindCardContractGenerateProcess协议生成请求参数,{}", JSONObject.toJSONString(commonContractCreatedV2Req));
            ContractCreatedResp contractCreatedResp = contractCallService.commonContractV2(commonContractCreatedV2Req);

            if (contractCreatedResp != null && SUCCESS_CODE.contains(contractCreatedResp.getResCode())) {
                List<ContractCreatedResp.ContractInfo> contractList = contractCreatedResp.getContractList();
                if (contractList == null || contractList.isEmpty()) {
                    log.warn("esign系统未知异常,请求成功，contractList为空");
                    throw new CjjServerException(FAIL_CODE, "esign系统未知异常", JSONObject.toJSONString(contractCreatedResp));
                }
                contractList.forEach(o -> {
                    contractLogService.insertContractLog(lendTransBo, o.getTemplateCode());
                });
                lendTransBo.setContractNames(contractList.stream().map(ContractCreatedResp.ContractInfo::getTemplateCode).collect(Collectors.toList()));
                contractParamService.insertContractParam(lendTransBo, commonContractCreatedV2Req);
                log.info("BindCardContractGenerateProcess协议生成请求成功,{}", JSONObject.toJSONString(contractCreatedResp));
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn("BindCardContractGenerateProcess协议生成请求处理异常,{}", e);
        }
        return createPausedProcessResult("协议生成重新发起申请", true);
    }

    /**
     * 封装协议生成请求参数
     *
     * @param lendTransBo
     * @return
     */
    private CommonContractCreatedV2Req convertCommonContractCreatedV2Req(LendTransBo lendTransBo) {
        CommonContractCreatedV2Req commonContractCreatedV2Req = new CommonContractCreatedV2Req();
        commonContractCreatedV2Req.setReqSerial(UUID.randomUUID().toString());
        commonContractCreatedV2Req.setContractSerial(lendTransBo.getStageOrderNo());
        commonContractCreatedV2Req.setBizSerial(lendTransBo.getStageOrderNo());
        commonContractCreatedV2Req.setBanks(Arrays.asList(lendTransBo.getBank()));
        commonContractCreatedV2Req.setUid(lendTransBo.getUid());
        commonContractCreatedV2Req.setSignDate(new Date());
        commonContractCreatedV2Req.setScenePeriod(SCENE_PERIOD);
        commonContractCreatedV2Req.setSceneType("LOAN_STEP");

        if(lendTransBo.isContractMigrate()){
            commonContractCreatedV2Req.setGrayScale(true);
        }

        return commonContractCreatedV2Req;
    }
}