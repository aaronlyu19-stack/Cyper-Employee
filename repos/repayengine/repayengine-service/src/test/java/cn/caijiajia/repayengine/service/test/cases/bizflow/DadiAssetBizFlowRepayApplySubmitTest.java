//package cn.caijiajia.repayengine.service.test.cases.bizflow;
//
//import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
//import cn.caijiajia.repayengine.service.test.constants.ConfplusUDefineEnum;
//import cn.caijiajia.repayengine.service.test.data.TestUserInfoStore;
//import cn.caijiajia.repayengine.service.test.mock.repayengine.GrayRouteMock;
//import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
//import org.junit.Ignore;
//import org.junit.Test;
//
///**
// * @author liMingLiang
// * @date 2020/9/1
// */
//public class DadiAssetBizFlowRepayApplySubmitTest extends AbstractBizFlowRepayApplySubmitTest {
//
//    /**
//     * test 1.大地保险还款试算
//     * test 2.大地保险还款主流程
//     * test 3.默认重资产3.0.0
//     * test 4.默认payment扣款
//     **/
////    @Test
////    @Ignore
////    public void testBizFlowVh3FeeCalculatorV2() {
////        RepayApplySubmitReq req = buildRepayApplySubmitReq(TestUserInfoStore.USER_DADI, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_DADI));
////        GrayRouteMock.stab4Enabled(grayRepayBizFlowRouteService);
////        modifiedConfig(ConfplusUDefineEnum.FEE_CALCULATOR_TRIAL_V2_ENABLED);
////        applyRepayTrial4Stage(req);
////        repayApplyBizFlowService.repayApply(req);
////    }
////
////    protected void modifiedConfig(ConfplusUDefineEnum code) {
////        configModifiedSelector.updateConfigItem(code.getFileName(), code.getConfigName());
////    }
//
//}
