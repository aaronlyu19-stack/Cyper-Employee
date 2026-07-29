package cn.caijiajia.repayengine.service.test.mock.repayengine;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.service.repay.impl.RepayApplyBizFlowServiceImpl;
import org.mockito.Mockito;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/2/25 17:43
 **/
public class ControllerMock {

    public static void stab(RepayApplyBizFlowServiceImpl repayApplyBizFlowService) {
        RepayApplySubmitResp repayApplySubmitResp = Mockito.mock(RepayApplySubmitResp.class);
        RepayApplySubmitReq repayApplySubmitReq = Mockito.mock(RepayApplySubmitReq.class);
        repayApplySubmitReq.setRepayWay(RepayWay.MANUAL_REPAY);
        repayApplySubmitResp.setRepayApplyNo("repay_apply_no_0000_0000_0002");
        repayApplySubmitResp.setBizSeries("biz_series_0000_0000_0002");
        repayApplySubmitResp.setStatus(RepayStatus.SUCCESS);
        Mockito.when(repayApplyBizFlowService.repayApply(repayApplySubmitReq)).thenReturn(repayApplySubmitResp);
    }
}
