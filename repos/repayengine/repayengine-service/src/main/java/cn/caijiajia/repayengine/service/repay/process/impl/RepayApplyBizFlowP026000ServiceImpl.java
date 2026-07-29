package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */
@Builder
@Getter
@Setter
@Slf4j
public class RepayApplyBizFlowP026000ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayEngineProducer repayEngineProducer;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P026000;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //组织返回报文
        repayContext.setResp(RepayApplyResp.builder()
                .bizSeries(repayContext.getBizSerial())
                .repayApplyNo(repayContext.getBo().getRepayApplyNo())
                .status(repayContext.getBo().getRepayStatus())
                .desc(repayContext.getBo().getRepayStatus().getCaption())
                .message(repayContext.getMessage())
                .weChatParams(repayContext.getBo().getWeChatParams())
                .thirdPayParams(repayContext.getBo().getThirdPayParams())
                .build());
        return createSuccessProcessResult();
    }
}
