package cn.caijiajia.accountingoperation.bizflow.manualdeduct.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionTrailResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.impl.querycard.AoCardServiceImpl;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @program: accountingoperation-parent
 * @description: 数据脱敏
 * @author: moruihai
 * @create: 2021-08-02 19:53
 **/
@Service("manualDeductDataMaskingProcess")
@Slf4j
public class ManualDeductDataMaskingProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        ManualDeductionTrailResp trailResp = manualDeductContext.getTrailResp();
        if (trailResp != null && CollectionUtils.isNotEmpty(trailResp.getOrderInfoList())) {
            trailResp.getOrderInfoList().forEach(item -> {
                if (StringUtils.isNotBlank(item.getDefaultDebitCardNo())) {
                    item.setDefaultDebitCardNo(AoCardServiceImpl.maskCardNo(item.getDefaultDebitCardNo()));
                }
            });
        }

        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductDataMaskingProcess;
    }
}
