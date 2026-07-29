package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.contract.common.req.create.LendBankContractCreatedV2Req;
import cn.caijiajia.contract.common.resp.ContractCreatedResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractParamService;
import cn.caijiajia.fundcore.service.fundcore.esign.ContractCallService;
import cn.caijiajia.fundcore.service.fundcore.esign.param.StandContractEsignParamGenerator;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ContractEsignGenerateProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private ContractCallService contractCallService;
    @Autowired
    private List<IContractEsignGenerateService> services;
    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ContractParamService contractParamService;
    @Autowired
    private StandContractEsignParamGenerator standContractEsignParamGenerator;

    private static final List<Integer> SUCCESS_CODE = Lists.newArrayList(100, 200);
    private static final int FAIL_CODE = 400;

    /**
     * 生成授信/借款协议
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("ContractEsignGenerateProcess,协议生成请求开始处理,{}", JSONObject.toJSONString(lendTransBo));
        try {
            // 获取标准协议参数的灰度规则，left为灰度，right为空跑, 灰度 和空跑互斥
            Pair<Boolean, Boolean> gray2Empty = standContractEsignParamGenerator.checkGray2RryRun(lendTransBo);
            boolean contractCreatedFlag = false;

            // 判断为灰度，则此流程不处理
            if (!gray2Empty.getLeft()) {
                BankContractCreatedReq bankContractCreatedReq = ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(lendTransBo.getBank()), contractEsignGenerateService).encapsulateMsg(lendTransBo, processContext);
                log.info("ContractEsignGenerateProcess,协议生成请求参数,{}", JSONObject.toJSONString(bankContractCreatedReq));
                // 构建 协议系统v2版本的请求， 根据灰度规则 判断是否返回
                LendBankContractCreatedV2Req lendBankContractCreatedV2Req = contractCallService.buildV2Req(bankContractCreatedReq, lendTransBo);

                // 如果命中协议系统 v2的请求，则执行v2的协议升成，否则按照原有规则升成
                if (lendBankContractCreatedV2Req != null) {
                    contractCreatedFlag = contractCreatedV2(processContext, lendTransBo, lendBankContractCreatedV2Req);
                } else {
                    contractCreatedFlag = oldContractCreated(processContext, lendTransBo, bankContractCreatedReq);
                    //V1-->V3空跑
                    contractCallService.buildV3DryRun(bankContractCreatedReq, lendTransBo, false);
                }

            }

            // 灰度或者空跑有一个命中则开始处理
            if (gray2Empty.getLeft() || gray2Empty.getRight()) {
                try {
                    BankContractCreatedReq bankContractCreatedReq = standContractEsignParamGenerator.encapsulateMsg(lendTransBo, processContext);
                    log.info("StandContractEsignParamGenerator,协议生成请求参数,{}", JSONObject.toJSONString(bankContractCreatedReq));
                    // 构建 协议系统v2版本的请求， 根据灰度规则 判断是否返回
                    LendBankContractCreatedV2Req lendBankContractCreatedV2Req = contractCallService.buildV2Req(bankContractCreatedReq, lendTransBo);
                    // 判断是否需要灰度
                    if (gray2Empty.getLeft()) {
                        contractCreatedFlag = contractCreatedV2(processContext, lendTransBo, lendBankContractCreatedV2Req);
                    } else {
                        // 进行空跑验证
                        contractCallService.buildV3DryRun(bankContractCreatedReq, lendTransBo,true);
                    }
                } catch (Exception e) {
                    log.warn("StandContractEsignParamGenerator,协议生成请求处理异常,{}", e);
                }
            }
            if (contractCreatedFlag) {
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn("ContractEsignGenerateProcess,协议生成请求处理异常,{}", e);
        }
        return createPausedProcessResult("协议生成重新发起申请", true);
    }

    private boolean oldContractCreated(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo, BankContractCreatedReq bankContractCreatedReq) {
        ContractCreatedResp contractCreatedResp = contractCallService.bankContract(bankContractCreatedReq);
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
            contractParamService.insertContractParam(lendTransBo, bankContractCreatedReq);
            log.info("ContractEsignGenerateProcess协议生成请求成功,{}", JSONObject.toJSONString(contractCreatedResp));
            processContext.addFact("applyStatus", StatusEnum.SUCCESS.name());
            return true;
        }
        return false;
    }

    private boolean contractCreatedV2(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo, LendBankContractCreatedV2Req lendBankContractCreatedV2Req) {
        ContractCreatedResp contractCreatedResp = contractCallService.bankContractV2(lendBankContractCreatedV2Req);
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
            contractParamService.insertContractParam(lendTransBo, lendBankContractCreatedV2Req);
            log.info("ContractEsignGenerateProcess协议生成请求成功,{}", JSONObject.toJSONString(contractCreatedResp));
            processContext.addFact("applyStatus", StatusEnum.SUCCESS.name());
            return true;
        }
        return false;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
