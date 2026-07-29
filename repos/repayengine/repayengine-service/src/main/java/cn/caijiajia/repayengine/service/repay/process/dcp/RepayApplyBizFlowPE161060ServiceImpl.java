package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 组织返回报文
 * @author: wuqingwu
 * @create: 2024/04/02 17:42
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE161060)
public class RepayApplyBizFlowPE161060ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private IRepayApplyService repayApplyService;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE161060;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //更新为扣款中
        repayApplyService.updateStatus(repayContext.getBo().getRepayApplyNo(), RepayStatus.PROCESSING,
                RepayStatus.PROCESSING.getCaption(), CommonConst.REPAY_ENGINE);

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
