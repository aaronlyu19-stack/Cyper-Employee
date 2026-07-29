package cn.caijiajia.fundcore.service.pipeline.lend.ajtrust;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 爱建信托合同查询
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutAjtrustContractQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CommonService commonService;
    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();

        QuotaHandleResult contractResult = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.CONTRACT_PATH_NOTIFY, lendForm.getBizSerial(), QuotaHandleResult.class);
        if (contractResult == null) {
            String bank = lendTransBo.getBank();
            contractResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_QUERY,
                    JSONObject.toJSONString(lendTransBo), QuotaHandleResult.class);

            if (contractResult == null || contractResult.getStatus() == StatusEnum.PROCESS) {
                return createPausedProcessResult("爱建信托合同查询未返回终态");
            }

            if (commonService.verifyTimeOut(context, lendTransBo.getLendForm(), getName()) && contractResult.getStatus() == StatusEnum.FAIL) {
                context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
                context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
                QuotaHandleResult lendResult = QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(contractResult.getRetMsg())
                        .retCode(contractResult.getRetCode())
                        .build();
                lendTransBo.getLendProcess().setLendResult(lendResult);
                return createSuccessProcessResult();
            }
        }

        if (StringUtils.isBlank(contractResult.getContractDownloadUrl())) {
            return createPausedProcessResult("爱建信托合同查询未返回终态");
        }
        lendTransBo.getDataJson().put("ajtrustSftpContractUrl",contractResult.getContractDownloadUrl());
        lendTransBo.getDataJson().put("ajtrustContractNo",contractResult.getContractNo());
        context.addFact(DecisionInputConstant.CONTRACT_QUERY_STATUS, StatusEnum.SUCCESS);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
