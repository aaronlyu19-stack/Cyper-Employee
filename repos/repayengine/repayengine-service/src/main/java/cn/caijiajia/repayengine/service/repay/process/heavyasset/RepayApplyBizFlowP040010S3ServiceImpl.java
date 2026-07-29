package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.LoanTagCalcExport;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.service.loantag.LoanStagePlanTagService;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040010S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private LoanStagePlanTagService loanStagePlanTagService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040010S3;
    }

    @Override
    public void destroy() {

    }

    /**
     * 获取还款单
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        //添加还款视图埋点
        repayFlowTraceProxy.applyRepayTrial(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getStageOrderWrapperList();
        try {
            dealTrial(repayApplyBo, stageOrderWrapperList);
        } catch (Exception e) {
            RE_LOG.warn(e, "还款试算「P040010S3」发生异常");
            repayContext.setMessage(e.getMessage());
            throw e;
        }

        return createSuccessProcessResult();
    }

    private void dealTrial(RepayApplyBo repayApplyBo, List<StageOrderWrapper> stageOrderWrapperList) {
        int repayTotalAmount = 0;

        for (BaseRepaymentBill repaymentBillItem : repayApplyBo.getRepaymentBillList()) {
            ByStagePlanRepaymentBill repaymentBill = (ByStagePlanRepaymentBill) repaymentBillItem;
            RepayTrialV3Resp repayTrialV3Resp = repayTrialService.repayTrialV3(repaymentBill, repayApplyBo,null);
            checkRepayTrialResp(repayTrialV3Resp, repaymentBill);
            repayTotalAmount += repayTrialV3Resp.getRepayAmount();
            repayTrialService.saveTrialResultV3(repaymentBill, repayTrialV3Resp, stageOrderWrapperList, repayApplyBo);
            saveStagePlanTag(repaymentBill.fetchExtInfo(), stageOrderWrapperList);
        }

        if (repayTotalAmount != repayApplyBo.getRepayAmount()) {
            //添加还款视图埋点
            repayFlowTraceProxy.trialInterrupt(FlowTraceBo.builder().uid(repayApplyBo.getUid()).repayLifeToken(repayApplyBo.getBizSerial()).build());
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT, String.valueOf(repayApplyBo.getRepayAmount()), String.valueOf(repayTotalAmount));
        }
    }

    private void checkRepayTrialResp(RepayTrialV3Resp repayTrialV3Resp, BaseRepaymentBill repaymentBill) {
        if (repaymentBill.getRepayAmount() != repayTrialV3Resp.getRepayAmount()) {
            RE_LOG.warn(null, LogPayLoad.of(String.format(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT.getMsg(),
                    repaymentBill.getRepayAmount(), repayTrialV3Resp.getRepayAmount()), repaymentBill.getRepaymentBillNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                    String.valueOf(repaymentBill.getRepayAmount()), String.valueOf(repayTrialV3Resp.getRepayAmount()));
        }
    }




    /**
     * 保存loan分期信息中记录的标签
     */
    @SuppressWarnings("DuplicatedCode")
    private void saveStagePlanTag(DeductBillExtInfo fetchExtInfo, List<StageOrderWrapper> stageOrderWrapperList) {
        Set<String> tagSet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .map(StageOrderWrapper.StagePlan::getHandleTagType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        Set<String> assetBankSet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getBank)
                .map(Enum::name)
                .collect(Collectors.toSet());
        LoanTagCalcExport export = loanStagePlanTagService.calcExport(tagSet, assetBankSet).orElse(null);
        fetchExtInfo.setLoanTagCalcExport(export);
    }
}
