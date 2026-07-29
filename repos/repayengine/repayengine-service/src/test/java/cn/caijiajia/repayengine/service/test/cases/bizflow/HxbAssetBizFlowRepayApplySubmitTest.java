//package cn.caijiajia.repayengine.service.test.cases.bizflow;
//
//import cn.caijiajia.repayengine.common.enums.RepayStatus;
//import cn.caijiajia.repayengine.common.req.RepayApplyResultReq;
//import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
//import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
//import cn.caijiajia.repayengine.service.test.data.TestUserInfoStore;
//import cn.caijiajia.repayengine.service.test.mock.repayengine.GrayRouteMock;
//import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
//import org.junit.Assert;
//import org.junit.Ignore;
//import org.junit.Test;
//
///**
// * @author liMingLiang
// * @date 2020/9/3
// */
//public class HxbAssetBizFlowRepayApplySubmitTest extends AbstractBizFlowRepayApplySubmitTest {
//
//    /**
//     * test 1.福祺华夏还款试算
//     * test 2.福祺华夏还款主流程
//     * test 3.默认重资产3.0.0
//     **/
////    @Test
////    @Ignore
////    public void testBizFlowVh300Hxb() throws InterruptedException {
////        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(TestUserInfoStore.USER_FUQIHXB, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_FUQIHXB));
////        GrayRouteMock.stab4Enabled(grayRouteService);
////        GrayRouteMock.stab4Enabled(grayRepayBizFlowRouteService);
////        repayApplySubmitReq.setGrayVersion("Vh3.0.1");
////        applyRepayTrial4Stage(repayApplySubmitReq);
////        RepayApplySubmitResp repayApplySubmitResp = repayApplyBizFlowService.repayApply(repayApplySubmitReq);
////        Assert.assertEquals("testBizFlowVh301Hxb 还款申请提交成功", RepayStatus.PROCESSING, repayApplySubmitResp.getStatus());
////        repayApplySubmitService.repayApplyResult(repayApplySubmitResp.getRepayApplyNo(),repayApplySubmitReq.getBizSerial());
////
////    }
//
//}
