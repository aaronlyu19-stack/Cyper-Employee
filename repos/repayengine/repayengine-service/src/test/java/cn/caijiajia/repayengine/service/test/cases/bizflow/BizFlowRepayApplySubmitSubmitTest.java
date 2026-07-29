//package cn.caijiajia.repayengine.service.test.cases.bizflow;
//
//import cn.caijiajia.repayengine.common.enums.RepayStatus;
//import cn.caijiajia.repayengine.common.req.RepayApplyResultReq;
//import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
//import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
//import cn.caijiajia.repayengine.service.constants.Constant;
//import cn.caijiajia.repayengine.service.test.data.TestUserInfoStore;
//import cn.caijiajia.repayengine.service.test.mock.repayengine.GrayRouteMock;
//import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections4.CollectionUtils;
//import org.apache.commons.lang3.ObjectUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.junit.Assert;
//import org.junit.Ignore;
//import org.junit.Test;
//
//import java.util.Map;
//
///**
// * @author liMingLiang
// * @date 2020/9/1
// */
//@Slf4j
//public class BizFlowRepayApplySubmitSubmitTest extends AbstractBizFlowRepayApplySubmitTest {
//
//    /**
//     * @test 1.重资产 Vh3.0.0 还款主流程 -PAYMENT 渠道扣款
//     * @test 2.还款试算
//     * @test 3.重资产还款结果单笔查询接口
//     * @test 4.Bizflow 重试机制
//     * @test 5.重资产调账额度
//     */
////    @Test
////    @Ignore
////    public void testBizFlowVh300Payment() {
////        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(TestUserInfoStore.USER_1, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_1));
////        preRepayApply(repayApplySubmitReq);
////        applyRepayTrial4Stage(repayApplySubmitReq);
////        RepayApplySubmitResp resp = repayApplyBizFlowService.repayApply(repayApplySubmitReq);
////        repayApplySubmitService.repayApplyResult(null,repayApplySubmitReq.getBizSerial());
////    }
////
////    private void preRepayApply(RepayApplySubmitReq req) {
////        if (CollectionUtils.isNotEmpty(req.getStagePlanItemList())) {
////            req.getStagePlanItemList().forEach(stagePlanItem -> {
////                stagePlanItem.setStageOrderNo(stagePlanItem.getOrderNo());
////            });
////        }
////        Map<String, String> grayConfig = grayRouteService.updateGrayVersion(req);
////        req.setGrayVersion(grayConfig.get(Constant.REPAYENGINE_GRAY_VERSION_KEY));
////        req.setGrayTag(ObjectUtils.defaultIfNull(req.getGrayTag(), grayConfig.get(Constant.REPAYENGINE_GRAY_TAG_KEY)));
////        //配合小贷+担保改造升级灰度规则
////        grayRouteService.updateVh310(req,grayConfig.get(Constant.REPAYENGINE_STAGE_ORDER_KEY));
////        if(StringUtils.isNotBlank(req.getSceneCode())){
////            req.fetchExtInfoMap().put(Constant.SCENE_CODE,req.getSceneCode());
////        }
////    }
////
////    /**
////     * @test 1.重资产 Vh3.0.0 还款主流程 -资方渠道扣款
////     * @test 2.还款试算
////     */
////    @Test
////    @Ignore
////    public void testBizFlowVh300Bgw() {
////        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(TestUserInfoStore.USER_1, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_1));
////        applyRepayTrial4Stage(repayApplySubmitReq);
////        repayApplyBizFlowService.repayApply(repayApplySubmitReq);
////    }
////
////    /**
////     * @test 1.重资产 Vh3.0.0 还款主流程 -微信支付还款
////     * @test 2.还款试算
////     */
////    @Test
////    @Ignore
////    public void testBizFlowVh300WeChat() {
////        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(TestUserInfoStore.USER_2, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_2));
////        refreshReqForWeChat(repayApplySubmitReq);
////        applyRepayTrial4Stage(repayApplySubmitReq);
////        repayApplyBizFlowService.repayApply(repayApplySubmitReq);
////    }
////
////    /**
////     * @test 1.轻资产 Vl3.0.0 还款主流程 - 资方扣款
////     * @test 2.还款试算
////     * @test 3.还款结果查询
////     */
////    @Test
////    @Ignore
////    public void testBizFlowVl300Bgw() {
////        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(TestUserInfoStore.USER_PSBCXJ, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_PSBCXJ));
////        GrayRouteMock.stab4Enabled(grayRepayBizFlowRouteService);
////        GrayRouteMock.stab4Enabled(grayRouteService);
////        applyRepayTrial4Stage(repayApplySubmitReq);
////        repayApplySubmitReq.setGrayVersion("Vl3.1.0");
////        repayApplyBizFlowService.repayApply(repayApplySubmitReq);
////    }
////
////
////    /**
////     * @test 1.重资产 Vh3.1.0 还款主流程 -小贷+担保
////     * @test 2.还款试算
////     */
////    @Test
////    @Ignore
////    public void testBizFlowVh310FocusLoan() {
////        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(TestUserInfoStore.USER_FOCUS_LOAN_ZHX, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_FOCUS_LOAN_ZHX));
////        //分期制还款按照分期试算
////        repayApplySubmitReq.setRepayAmount(null);
////        GrayRouteMock.stab4Enabled(grayRepayBizFlowRouteService);
////        GrayRouteMock.stab4TrialV3Enabled(grayRouteService);
////        applyRepayTrial4Stage(repayApplySubmitReq);
////        repayApplySubmitReq.setGrayVersion("Vh3.1.0");
////        repayApplyBizFlowService.repayApply(repayApplySubmitReq);
////    }
////
////
////    /**
////     * @test 1.还享花 Ve3.2.0 还款主流程（百信DCP订单，小贷担保订单，小贷无担保订单） 优惠券、溢缴款 + 银行卡还款
////     * @test 2.还款试算
////     * @test 3.还款结果查询
////     */
////    @Test
////    @Ignore
////    public void testBizFlowVe320DCP4Payment() throws InterruptedException {
////        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(TestUserInfoStore.USER_DCP, DataStoreUtil.getOrdersInfoByUserInfoList(TestUserInfoStore.USER_DCP));
////        GrayRouteMock.stab4Enabled(grayRepayBizFlowRouteService);
////        GrayRouteMock.stab4Enabled(grayRouteService);
////        applyRepayTrial4Bill(repayApplySubmitReq);
////        repayApplySubmitReq.setGrayVersion("Ve3.2.0");
////        RepayApplySubmitResp repayApplySubmitResp = repayApplyBizFlowService.repayApply(repayApplySubmitReq);
////        Assert.assertEquals("testBizFlowVe320DCP4Payment 还款申请提交成功", RepayStatus.INIT, repayApplySubmitResp.getStatus());
////        repayApplySubmitService.repayApplyResult(repayApplySubmitResp.getRepayApplyNo(),repayApplySubmitReq.getBizSerial());
////    }
////
////    /**
////     * @test 1.还享花 Ve3.2.0 还款主流程（小贷无担保订单） 优惠券、溢缴款 + 微信支付还款
////     * @test 2.还款试算
////     * @test 3.还款结果查询
////     */
////    public void testBizFlowVe320DCP4Wechat() {
////        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(TestUserInfoStore.USER_PSBCXJ, DataStoreUtil.getOrdersInfoByUserInfoList(TestUserInfoStore.USER_PSBCXJ));
////        GrayRouteMock.stab4Enabled(grayRepayBizFlowRouteService);
////        GrayRouteMock.stab4Enabled(grayRouteService);
////        applyRepayTrial4Bill(repayApplySubmitReq);
////        repayApplySubmitReq.setGrayVersion("Ve3.3.0");
////        repayApplyBizFlowService.repayApply(repayApplySubmitReq);
////    }
//}
