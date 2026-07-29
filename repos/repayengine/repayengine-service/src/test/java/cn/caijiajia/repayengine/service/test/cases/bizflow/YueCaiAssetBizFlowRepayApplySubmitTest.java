//package cn.caijiajia.repayengine.service.test.cases.bizflow;
//
//import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
//import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
//import cn.caijiajia.repayengine.service.test.data.TestUserInfoStore;
//import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
//import cn.caijiajia.schedulerplus.client.ShardingContext;
//import org.junit.Ignore;
//import org.junit.Test;
//import org.mockito.Mockito;
//
///**
// * @author liMingLiang
// * @date 2020/9/3
// */
//public class YueCaiAssetBizFlowRepayApplySubmitTest extends AbstractBizFlowRepayApplySubmitTest {
//    /**
//     * test 1.福祺华夏还款试算
//     * test 2.福祺华夏还款主流程
//     * test 3.默认重资产3.0.0
//     **/
////    @Test
////    @Ignore
////    public void testBizFlowVh300YueCai() {
////        RepayApplySubmitReq req = buildRepayApplySubmitReq(TestUserInfoStore.USER_YUECAI, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_YUECAI));
////        applyRepayTrial4Stage(req);
////        RepayApplySubmitResp resp = repayApplyBizFlowService.repayApply(req);
////    }
////
////    /**
////     * test 1.福祺华夏还款结果推送资方
////     **/
////    @Test
////    @Ignore
////    public void testBizFlowVh3AsyncPush() {
////        RepayApplySubmitReq req = buildRepayApplySubmitReq(TestUserInfoStore.USER_YUECAI, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_YUECAI));
////        applyRepayTrial4Stage(req);
////
////        RepayApplySubmitResp resp = repayApplyBizFlowService.repayApply(req);
////
////        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), "{}");
////        Mockito.reset(bankGatewayProxyService, standingBookFeignClient);
////        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), "{}");
////
////    }
//
//}
