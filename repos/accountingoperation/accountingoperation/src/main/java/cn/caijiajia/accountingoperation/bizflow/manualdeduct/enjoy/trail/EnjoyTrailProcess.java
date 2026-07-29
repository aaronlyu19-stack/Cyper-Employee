package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description: 试算流程-试算-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:01 下午
 */
@Slf4j
@Service("enjoyTrailProcess")
public class EnjoyTrailProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private EnjoyTrialService enjoyTrialService;

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("试算流程-试算-节点, enjoyTrailProcess = {}, enjoyManualDeductContext = {}", processContext.getBizSerial(), JSON.toJSONString(enjoyManualDeductContext));
        List<EnjoyTrailBO> enjoyTrailRespList = null;
        if (TradeTypeEnum.ORDER == enjoyManualDeductContext.getTradeType()) {
            enjoyTrailRespList = enjoyTrialService.handleBillRepayTrial(enjoyManualDeductContext.getUid(), enjoyManualDeductContext.getStmtNoList(), null, enjoyManualDeductContext.getRequestOrderInfoList());
        } else {
            enjoyTrailRespList = enjoyTrialService.handleBillRepayTrial(enjoyManualDeductContext.getUid(), enjoyManualDeductContext.getStmtNoList(), null, null);
        }
        enjoyManualDeductContext.setEnjoyTrailRespList(enjoyTrailRespList);
        return createSuccessProcessResult();
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoyTrailProcess;
    }
}
