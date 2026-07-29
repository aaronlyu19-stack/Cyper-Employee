package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan;

import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author 黄士民
 * @date 2024/10/29 10:51
 */
@Component
public class FundStandardXdCreditPortraitCheckProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BfFlowService flowService;

    private static final List<String> CREDIT_FINALLY_STATUS = Lists.newArrayList(CreditStatusEnum.SUCCESS.name(), CreditStatusEnum.DENIED.name());

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo != null && !creditInfo.getRsv3().equals(lendTransBo.getLendForm().getBizSerial())
                && !CREDIT_FINALLY_STATUS.contains(creditInfo.getCreditStatus())) {
            return createPausedProcessResult("有授信未到终态，暂停");
        }

        String creditScene = lendTransBo.getDataJson().getString("creditScene");
        CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUidAndStatus(lendForm.getUid(), CreditPortraitStatusEnum.UNKNOWN.name());
        if (creditInfo == null && creditPortrait != null && !lendForm.getBizSerial().equals(creditPortrait.getRsv1())) {
            return createPausedProcessResult("有查证流程未到终态，暂停");
        }

        if (StringUtils.isBlank(creditScene) || CreditScene.ADJUST_LIMIT.name().equals(creditScene) || CreditScene.LOAN_CENTRE.name().equals(creditScene)) {
            // 如果没有场景，代表是真借款,这个creditScene只有在非真实借款才会存
            if (StringUtils.isBlank(creditScene)) {
                StageOrder order = stageOrderService.getStageOrderByOrderAndFund(lendForm.getStageOrderNo(), BankEnum.FOCUS_PETTY_LOAN.name());
                boolean fbpOrderFinally = order == null || StringUtils.isNotBlank(order.getLoanReceiptNo());
                if (lendForm.getBank().equals(BankEnum.FOCUS_LOAN_XD.name()) && !fbpOrderFinally) {
                    return createPausedProcessResult("FBP订单未成功");
                }
            }

            if (creditInfo != null && CREDIT_FINALLY_STATUS.contains(creditInfo.getCreditStatus())) {
                // 贷中如果前面的授信已经成功，可以不用走授信流程。
                // 设置需要上传资料，更新人行记录为成功
                if (CreditScene.LOAN_CENTRE.name().equals(creditScene)) {
                    context.getFacts().put(DecisionInputConstant.FILE_TRANSFER_TO_DO, YesNoEnum.YES.name());
                    updateCreditPortrait(creditInfo, lendForm, creditScene);
                }
                context.getFacts().put(DecisionInputConstant.NEED_CREDIT_APPLY, YesNoEnum.NO.name());
            }
        }

        if (CreditScene.LOAN_FRONT.name().equals(creditScene)) {
            String needCreditApply = (String) context.getFacts().get(DecisionInputConstant.NEED_CREDIT_APPLY);
            // 贷中真实借款授信中，贷前需要走授信，需要校验贷中真实借款的授信是否有成功。
            List<CreditInfo> creditInfos = creditInfoService.queryCreditInfoMultipleByUid(lendForm.getUid());
            if (CollectionUtils.isNotEmpty(creditInfos) && YesNoEnum.YES.name().equals(needCreditApply)
                    && creditInfos.stream().anyMatch(info -> !CREDIT_FINALLY_STATUS.contains(info.getCreditStatus()))) {
                return createPausedProcessResult("有贷中授信未到终态");
            }
        }

        // 同步流程有处理中的子场景 等待前一笔到终态
        if (context.getFacts().containsKey(DecisionInputConstant.FACT_IS_FIRST_CREDIT) &&
                YesNoEnum.NO.name().equals(context.getFacts().get(DecisionInputConstant.FACT_IS_FIRST_CREDIT))) {
            String creditType = (String) context.getFacts().get(DecisionInputConstant.CREDIT_TYPE);
            String bizSerial = Objects.equals(creditType, "RH")
                    ? lendTransBo.getBizSerial() + "_CREDIT" : lendTransBo.getBizSerial() + "_RH";
            BfFlowInfo bfFlowInfo = flowService.queryBfFlow(bizSerial, BizFlowStatus.SUCCESS);
            if (bfFlowInfo == null) {
                return createPausedProcessResult("前一笔子场景业务流未到终态！");
            }
        }

        return createSuccessProcessResult();
    }

    /**
     * 如果不需要走授信，更新存在的人行记录
     *
     * @param creditInfo
     * @param lendForm
     * @param creditScene
     */
    private void updateCreditPortrait(CreditInfo creditInfo, LendForm lendForm, String creditScene) {
        CreditPortraitWithBLOBs creditPortraitWithBLOBs = creditPortraitService.queryCreditPortraitByBizSerial(lendForm.getBizSerial());
        if (creditPortraitWithBLOBs != null
                && CreditPortraitStatusEnum.UNKNOWN.name().equals(creditPortraitWithBLOBs.getStatus())) {
            creditPortraitWithBLOBs.setApplyNo(creditInfo.getRsv1());
            creditPortraitWithBLOBs.setStatus(creditInfo.getCreditStatus());
            creditPortraitWithBLOBs.setHbAuditStatus(creditInfo.getCreditStatus());
            creditPortraitWithBLOBs.setRsv2(creditInfo.getCreditNo());
            creditPortraitService.updateByPrimaryKeySelective(creditPortraitWithBLOBs);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
