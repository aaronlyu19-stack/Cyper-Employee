package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.repayreserve.enjoy.EnjoyOfflineRepayService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description: 提交扣款流程-试算结果对比-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:20 下午
 */
@Slf4j
@Service("enjoySubmitTrailCompareProcess")
public class EnjoySubmitTrailCompareProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private EnjoyTrialService enjoyTrialService;
    @Autowired
    private EnjoyCommonService enjoyCommonService;
    @Autowired
    private EnjoyOfflineRepayService enjoyOfflineRepayService;
    private static final String TRAIL_RESULT_CHECK = "trailResultCheck";

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("提交扣款流程-试算结果对比-节点, enjoySubmitTrailCompareProcess = {}", processContext.getBizSerial());
        EnjoySubmitReq submitReq = enjoyManualDeductContext.getSubmitReq();
        // 页面提交的金额
        int deductAmount = submitReq.getDeductAmount();

        List<EnjoyTrailBO> enjoyTrailRespList = enjoyManualDeductContext.getEnjoyTrailRespList();
        // 试算实还
        int repayAmount = enjoyTrailRespList.stream().mapToInt(enjoyTrailBO -> IntegerUtil.nullToZeroInt(enjoyTrailBO.getRepayAmount())).sum();
        log.info("deductAmount = {}, repayAmount = {}", deductAmount, repayAmount);
        Checker.checkAndThrowException(deductAmount != repayAmount, "提交金额与试算金额不一致，请核对");
        // 试算
        List<EnjoyTrailBO> enjoyTrailBOS = null;
        if (TradeTypeEnum.ORDER == enjoyManualDeductContext.getTradeType()) {
            enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(enjoyManualDeductContext.getUid(),
                    enjoyManualDeductContext.getStmtNoList(),
                    null, enjoyManualDeductContext.getRequestOrderInfoList());
        } else {
            enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(enjoyManualDeductContext.getUid(),
                    enjoyManualDeductContext.getStmtNoList(),
                    null, null);
        }
        int enjoyTrailRepayAmount = enjoyTrailBOS.stream().mapToInt(enjoyTrailBO -> IntegerUtil.nullToZeroInt(enjoyTrailBO.getRepayAmount())).sum();
        Checker.checkAndThrowException(deductAmount > enjoyTrailRepayAmount, "提交扣款金额大于还款金额，请刷新页面重新试算");
        if(enjoyTrailRepayAmount > repayAmount){
            // 部分还款标识
            enjoyManualDeductContext.setPartRepay(true);
        }
        // 账期校验
        enjoyCommonService.checkPackgeRepapy(enjoyManualDeductContext.getStmtNoList(), enjoyManualDeductContext.getUid(), enjoyManualDeductContext.getTradeType(), enjoyTrailRespList, deductAmount);
        return createSuccessProcessFlag(processContext, TRAIL_RESULT_CHECK, Indicator.Y.name());
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoySubmitTrailCompareProcess;
    }
}
