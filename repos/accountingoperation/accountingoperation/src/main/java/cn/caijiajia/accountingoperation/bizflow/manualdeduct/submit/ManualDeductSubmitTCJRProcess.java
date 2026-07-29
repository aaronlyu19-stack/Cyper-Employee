package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionSubmitReq;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 甜橙提交流程
 * @author: moruihai
 * @create: 2021-08-03 10:59
 **/

@Service("manualDeductSubmitTCJRProcess")
@Slf4j
public class ManualDeductSubmitTCJRProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;


    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        ManualDeductionSubmitReq submitReq = manualDeductContext.getSubmitReq();
        log.info("manualDeductSubmitTCJRProcess, {}", JSON.toJSONString(submitReq));

        List<TrailOrderInfo> trailOrderInfoList = submitReq.getTrailOrderInfoList();
        if (CollectionUtils.isEmpty(trailOrderInfoList)) {
            throw new CjjClientException(9999, "扣款订单信息不能为空");
        }
        List<String> orders = trailOrderInfoList.stream().map(TrailOrderInfo::getOrderNo).distinct().collect(Collectors.toList());
        // 处理甜橙提交流程-数据保存
        List<String> tcjrSubmitList = new ArrayList<>();
        for (String orderNo: orders) {
            manualDeductCommonService.manualDeductSubmitTCJRProcess(manualDeductContext, submitReq, orderNo, tcjrSubmitList);
        }
        manualDeductContext.setTcjrSubmitList(tcjrSubmitList);
        manualDeductContext.setFirstVisit(Indicator.Y.name());
        return createSuccessProcessResult();
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitTCJRProcess;
    }
}
