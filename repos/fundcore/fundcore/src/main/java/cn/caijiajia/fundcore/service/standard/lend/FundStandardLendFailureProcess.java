package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.WithdrawHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderResp;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.ContractSignEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 放款失败
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_COMPLETE)
public class FundStandardLendFailureProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {

    @Autowired
    private LendLogService lendLogService;

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.LEND, FundTransFLowStatusEnum.DONE);
    }

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Autowired
    private ContractSignLogService contractSignLogService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Resource
    private AccountLimitQueryService accountLimitQueryService;

    @Resource
    private FundConfigService fundConfigService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        List<StatusEnum> failStatusList = Arrays.asList(StatusEnum.FAIL, StatusEnum.FAILED);
        LendForm lendForm = lendTransBo.getLendForm();
        QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();
        if (quotaHandleResult != null && !failStatusList.contains(quotaHandleResult.getStatus())) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-放款非失败状态");
        }
        WithdrawHandleResult withdrawHandleResult = lendTransBo.getLendProcess().getWithdrawHandleResult();
        // 放款失败，结束处理
        String reason = withdrawHandleResult != null ? withdrawHandleResult.getRetMsg() :
                quotaHandleResult != null ? quotaHandleResult.getRetMsg() : null;
        if (StringUtils.isBlank(reason) && lendTransBo.getLendProcess() != null) {
            FundLendOrderResp fundLendOrderResp = lendTransBo.getLendProcess().getFundLendOrderResp();
            reason = fundLendOrderResp == null
                    ? "" : String.format("%s : %s", fundLendOrderResp.getRetCode(), fundLendOrderResp.getRetMsg());
        }
        operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterLendFail(processContext);
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if (creditResult == null) {
            lendTransBo.getLendProcess().setCreditResult(lendLogService.buildCreditApplyResult(lendForm));
        }
        if (StringUtils.isBlank(lendTransBo.getRejectPhase())) {
            lendTransBo.setRejectPhase(RejectPhaseEnum.LEND_FAILED_IN.name());
        }
        lendLogService.updateFailLendInfo(lendForm.getBizSerial(),
                lendForm.getStageOrderNo(),
                reason, lendTransBo);
        lendLogService.sendMessage(lendForm, reason, lendTransBo.getApplyNo());
        deleteContractSignLog(lendTransBo);

        processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);

        // 放款失败若为轻资产资方，查询资方额度汇总信息查询接口，更新授信额度信息，有更新则通知额度系统
        lightAssetSyncFundAccountInfoAndNoticeRiskEngineCreditChange(lendForm.getUid(), lendTransBo.getBank(), lendTransBo.getAssetId());

        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    public void deleteContractSignLog(LendTransBo lendTransBo){
        try{
            Map<String,Object> contractSignLogMap = lendTransBo.getContractSignLogMap();
            if(contractSignLogMap != null && !contractSignLogMap.isEmpty()){
                contractSignLogMap.forEach((k,v)->{
                    if(!isNeedRecharge(v.toString(),lendTransBo.getUid(),lendTransBo.getBank())){
                        contractSignLogService.deleteContractSignLogAfterLendFail(lendTransBo.getStageOrderNo(),k,lendTransBo.getBank());
                    }
                });
            }
        }catch (Exception e){
            log.warn("FundStandardLendFailureProcess协议处理异常,{}", e);
        }
    }

    private boolean isNeedRecharge(String rechargeScence,String uid,String bank){
        if(rechargeScence.equals(ContractSignEnum.LEND_FAIL_RECHARGE.name())){
            CreditInfoCondition creditInfoCondition = CreditInfoCondition.builder().uid(uid).bank(bank).build();
            CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(creditInfoCondition);
            if(Objects.nonNull(creditInfo)){
                return true;
            }
        }
        return false;
    }

    /**
     * 轻资产资方，查询资方额度汇总信息查询接口，更新授信信息，通知额度系统
     * @param uid 用户id
     * @param bank 资方code
     * @param assetId 资金包id
     */
    private void lightAssetSyncFundAccountInfoAndNoticeRiskEngineCreditChange(String uid, String bank, String assetId){
        try {
            if (!fundConfigService.ifLightAsset(bank)) {
                return;
            }
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(uid).bank(bank)
                    .assetId(assetId).build());
            // 查询资方额度汇总信息查询接口，更新授信信息，通知额度系统
            AccountInfoResp accountInfo = accountLimitQueryService.getAccountInfo(creditInfo);
            log.info("FundStandardLendFailureProcess调用资方查询额度汇总信息接口，结果为：{}", JSON.toJSONString(accountInfo));
        } catch (Exception e) {
            log.warn("FundStandardLendFailureProcess通知额度系统更新额度数据异常，uid：{}，bank：{}，assetId：{}", uid, bank, assetId, e);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
