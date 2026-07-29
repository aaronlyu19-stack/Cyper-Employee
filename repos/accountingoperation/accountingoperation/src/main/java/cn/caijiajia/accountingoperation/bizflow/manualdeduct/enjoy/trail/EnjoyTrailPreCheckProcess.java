package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyTrailReq;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 试算流程-前置流程校验-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 3:05 下午
 */
@Slf4j
@Service("enjoyTrailPreCheckProcess")
public class EnjoyTrailPreCheckProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    private static final String TRAIL_PRE_CHECK = "trailPreCheck";

    @Autowired
    private EnjoyCommonService enjoyCommonService;

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("试算流程-前置流程校验-节点, enjoyTrailPreCheckProcess = {}, enjoyManualDeductContext = {}", processContext.getBizSerial(), JSON.toJSONString(enjoyManualDeductContext));
        // 过滤订单
        List<LoanInfoNewItemFeign> orderNoInfoTnqBill = enjoyCommonService.checkAndGetLoanInfo(enjoyManualDeductContext);
        // 订单类型信息增强
        enjoyCommonService.enhanceEnjoyManualDeductInfo(enjoyManualDeductContext, orderNoInfoTnqBill);
        return createSuccessProcessFlag(processContext, TRAIL_PRE_CHECK, Indicator.Y.name());
    }



    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoyTrailPreCheckProcess;
    }

}
