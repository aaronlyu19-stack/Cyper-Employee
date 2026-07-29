//package cn.caijiajia.repayengine.service.test.cases.event;
//
//import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
//import cn.caijiajia.repayengine.common.req.QueryRefundBillReq;
//import cn.caijiajia.repayengine.common.req.QueryRepayApplyReq;
//import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
//import cn.caijiajia.repayengine.common.req.base.BasePagingReq;
//import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
//import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
//import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
//import cn.caijiajia.repayengine.service.test.data.TestUserInfoStore;
//import cn.caijiajia.repayengine.service.test.mock.bgw.Bgw4LightAssetBankMock;
//import cn.caijiajia.repayengine.service.test.mock.repayengine.GrayRouteMock;
//import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
//import cn.caijiajia.schedulerplus.client.ShardingContext;
//import org.junit.Ignore;
//import org.junit.Test;
//
//import java.time.Instant;
//import java.time.ZoneId;
//import java.time.ZonedDateTime;
//import java.util.Date;
//
///**
// * @author liMingLiang
// * @date 2020/9/1
// */
//public class EventRepayApplySubmitSubmitTest extends AbstractEventRepayApplySubmitTest {
//
//
////    @Test
////    @Ignore
////    public void testEventPayment() {
////        RepayApplySubmitReq req = buildRepayApplySubmitReq(TestUserInfoStore.USER_1, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_1));
////        GrayRouteMock.stab4Disable(grayRepayBizFlowRouteService);
////        req.setGrayVersion("Vh3.0.1");
////        RepayApplySubmitResp resp = repayApplyBizFlowService.repayApply(req);
////
////        //repayTestController.repayApplyResult(resp.getRepayApplyNo());
////        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), "{}");
////        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), "{}");
////
////        QueryRepayApplyReq queryRepayApplyReq = buildQueryRepayApplyReq(req, resp, new QueryRepayApplyReq());
////        QueryRepayApplyDef def = modelMapper.map(queryRepayApplyReq, QueryRepayApplyDef.class);
////        dataManageService.queryRepayApply(def);
////        QueryDeductBillReq queryDeductBillReq = buildQueryDeductBillReq(req, resp, new QueryRepayApplyReq());
////        QueryDeductBillDef queryDeductBillDef = modelMapper.map(queryDeductBillReq, QueryDeductBillDef.class);
////        dataManageService.queryDeductBill(queryDeductBillDef);
////        dataManageService.queryRefundBill(buildQueryRefundBillReq(req, resp, new QueryRepayApplyReq()));
////    }
////
////    private QueryRefundBillReq buildQueryRefundBillReq(RepayApplySubmitReq req, RepayApplySubmitResp resp, QueryRepayApplyReq queryRepayApplyReq) {
////        QueryRefundBillReq pagingReq = buildBasePagingReq(req, new QueryRefundBillReq());
////        pagingReq.setUid(req.getUid());
////        pagingReq.setStageOrderNo(DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_1).getOrderNo());
////        return pagingReq;
////    }
////
////    private QueryDeductBillReq buildQueryDeductBillReq(RepayApplySubmitReq req, RepayApplySubmitResp resp, QueryRepayApplyReq queryRepayApplyReq) {
////        QueryDeductBillReq pagingReq = buildBasePagingReq(req, new QueryDeductBillReq());
////        pagingReq.setRepayApplyNo(resp.getRepayApplyNo());
////        return pagingReq;
////    }
////
////    private QueryRepayApplyReq buildQueryRepayApplyReq(RepayApplySubmitReq req, RepayApplySubmitResp resp, QueryRepayApplyReq queryRepayApplyReq) {
////        QueryRepayApplyReq pagingReq = buildBasePagingReq(req, new QueryRepayApplyReq());
////        pagingReq.setUid(req.getUid());
////        return pagingReq;
////    }
////
////    private <T extends BasePagingReq> T buildBasePagingReq(RepayApplySubmitReq req, T pagingReq) {
////        ZonedDateTime dateTime = ZonedDateTime.ofInstant(Instant.now(), ZoneId.systemDefault());
////        pagingReq.setPageNum(1);
////        pagingReq.setPageSize(10);
////        pagingReq.setOrder(BasePagingReq.Order.ASC);
////        pagingReq.setTimeStart(Date.from(dateTime.minusMinutes(1).toInstant()));
////        pagingReq.setTimeEnd(Date.from(dateTime.plusMinutes(1).toInstant()));
////        return pagingReq;
////    }
////
////    @Test
////    @Ignore
////    public void testEventBg() {
////        RepayApplySubmitReq req = buildRepayApplySubmitReq(TestUserInfoStore.USER_1, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_1));
////        refreshReqForEvent(req);
////        Bgw4LightAssetBankMock.stab(bankGatewayProxyService);
////
////        RepayApplySubmitResp resp = repayApplyBizFlowService.repayApply(req);
////        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), "{}");
////        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), "{}");
////    }
////
////    @Test
////    @Ignore
////    public void testEventWeChat() {
////        RepayApplySubmitReq req = buildRepayApplySubmitReq(TestUserInfoStore.USER_1, DataStoreUtil.getOrdersInfoByUserInfo(TestUserInfoStore.USER_1));
////        refreshReqForEvent(req);
////        refreshReqForWeChat(req);
////
////        RepayApplySubmitResp resp = repayApplyBizFlowService.repayApply(req);
////        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), "{}");
////        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), "{}");
////    }
//}
