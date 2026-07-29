package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyTrailReq;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description: 提交扣款流程-试算-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:15 下午
 */
@Slf4j
@Service("enjoySubmitTrailProcess")
public class EnjoySubmitTrailProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private EnjoyTrialService enjoyTrialService;

    @Autowired
    private EnjoyCommonService enjoyCommonService;
    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("提交扣款流程-试算-节点, EnjoySubmitTrailProcess = {}", processContext.getBizSerial());
        // 过滤订单
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = enjoyCommonService.checkAndGetLoanInfo(enjoyManualDeductContext);
        // 订单类型信息增强
        enjoyCommonService.enhanceEnjoyManualDeductInfo(enjoyManualDeductContext, orderNoInfoTnqBill);
        List<EnjoyTrailBO> enjoyTrailRespList = null;
        if (TradeTypeEnum.ORDER == enjoyManualDeductContext.getTradeType()) {
            enjoyTrailRespList = enjoyTrialService.handleBillRepayTrial(enjoyManualDeductContext.getUid(),
                    enjoyManualDeductContext.getStmtNoList(),
                    enjoyManualDeductContext.getSubmitReq().getDeductAmount(), enjoyManualDeductContext.getRequestOrderInfoList());
        } else {
            enjoyTrailRespList = enjoyTrialService.handleBillRepayTrial(enjoyManualDeductContext.getUid(),
                    enjoyManualDeductContext.getStmtNoList(),
                    enjoyManualDeductContext.getSubmitReq().getDeductAmount(), null);
        }
        enjoyManualDeductContext.setEnjoyTrailRespList(enjoyTrailRespList);
        return createSuccessProcessResult();
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoySubmitTrailProcess;
    }
}
