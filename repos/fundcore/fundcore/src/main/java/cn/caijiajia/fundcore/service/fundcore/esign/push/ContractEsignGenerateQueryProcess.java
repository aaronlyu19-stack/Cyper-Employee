package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractInfoQueryReq;
import cn.caijiajia.contract.common.resp.ContractCreatedQueryResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.infoupload.build.FundStandardEsignSubTransferReqBuilder;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.PropertyPlaceholderHelper;
import org.springframework.util.SystemPropertyUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ContractEsignGenerateQueryProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private StagePlanService stagePlanService;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;
    private static final int SUCCESS_CODE = 200;
    private static final int FAIL_CODE = 400;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_CONTRACT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            //增加担保费文件生成后同步资方担保费逻辑
            stagePlanService.dealWarrantyFee(lendTransBo.getStageOrderNo(),lendTransBo.getBank(),true,null);
            ContractInfoQueryReq contractInfoQueryReq = ContractInfoQueryReq.builder()
                    .uid(lendTransBo.getUid())
                    .templateCodeList(lendTransBo.getContractNames())
                    .bizSerial(lendTransBo.getStageOrderNo()).build();
            log.info("ContractEsignGenerateProcess协议查询处理中,{}", JSONObject.toJSONString(contractInfoQueryReq));
            ContractCreatedQueryResp contractCreatedQueryResp = contractFeignClient.queryContractInfo(contractInfoQueryReq);
            if (contractCreatedQueryResp != null
                    && contractCreatedQueryResp.getContractInfoList() != null
                    && !contractCreatedQueryResp.getContractInfoList().isEmpty()) {
                List<ContractCreatedQueryResp.ContractInfo> contractList = contractCreatedQueryResp.getContractInfoList();
                contractList.forEach(o -> {
                    if (SUCCESS_CODE == o.getResCode()) {
                        contractLogService.updateSuccessContractLogByEsignInterface(o.getBizSerial(), o.getTemplateCode(), o.getContractPath(), contractBucket);
                        contractSignLogService.insertContractSignLogInContractQuery(o,lendTransBo.getBank(),lendTransBo.getUid());
                        convertContractSignLogMap(o,lendTransBo);
                        lendTransBo.getContractNames().remove(o.getTemplateCode());
                    }
                });
                List<ContractCreatedQueryResp.ContractInfo> failList = contractList.stream().filter(o -> o.getResCode() != SUCCESS_CODE).collect(Collectors.toList());
                if (failList != null && !failList.isEmpty()) {
                    log.info("ContractEsignGenerateProcess协议部分未生成重新查询,{}", JSONObject.toJSONString(contractCreatedQueryResp));
                    return createPausedProcessResult("协议部分未生成重新查询", true);
                }
                log.info("ContractEsignGenerateProcess协议查询请求成功,{}", JSONObject.toJSONString(contractCreatedQueryResp));
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn("ContractEsignGenerateProcess协议查询请求处理异常,{}", e);
        }
        return createPausedProcessResult("协议查询异常重新查询", true);
    }

    private void convertContractSignLogMap(ContractCreatedQueryResp.ContractInfo contractInfo,LendTransBo lendTransBo){
        try{
            Map<String,Object> contractSignLogMap = lendTransBo.getContractSignLogMap();
            if(contractSignLogMap == null){
                contractSignLogMap = new HashMap<>();
            }
            contractSignLogMap.put(contractInfo.getTemplateCode(),contractInfo.getRechargeScene());
            lendTransBo.setContractSignLogMap(contractSignLogMap);

            // 如果配置了资方文件名，将协议返回的结果保存到上下文
            Optional.ofNullable(contractInfo.getFundFileName()).ifPresent(fundName -> lendTransBo.getDataJson().put(fundName, contractInfo));
        }catch (Exception e){
            log.warn("ContractEsignGenerateQueryProcess.convertContractSignLogMap协议处理异常,{}", e);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
