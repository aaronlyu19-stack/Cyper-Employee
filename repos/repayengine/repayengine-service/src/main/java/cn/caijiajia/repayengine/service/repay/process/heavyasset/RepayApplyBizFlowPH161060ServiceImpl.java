package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 组织返回报文
 * @author: wuqingwu
 * @create: 2023/09/06 10:49
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH161060)
public class RepayApplyBizFlowPH161060ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH161060;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //组织返回报文
        repayContext.setResp(RepayApplyResp.builder()
                .bizSeries(repayContext.getBizSerial())
                .repayApplyNo(repayContext.getBo().getRepayApplyNo())
                .status(RepayStatus.PROCESSING)
                .desc(RepayStatus.PROCESSING.getCaption())
                .message(repayContext.getMessage())
                .weChatParams(repayContext.getBo().getWeChatParams())
                .thirdPayParams(repayContext.getBo().getThirdPayParams())
                .build());
        return createSuccessProcessResult();

    }
}
