package cn.caijiajia.channelcore.difference.tcfq.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.tcfq.service.repay.TcfqRepayPlanService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqRepayengineRepayResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqRepayengineRepayResultRabbitMqHandler handler;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private TcfqRepayPlanService tcfqRepayPlanService;

    @Test
    public void test() throws Exception {
        RepayApplyResultMsg request = JSONObject.parseObject("{\"result\":\"REPAY_FAIL\",\"uid\":\"cd967c57-6755-476d-9b32-c06303acd935\",\"amount\":41202,\"orderNo\":\"AS202111031052291\",\"periodNos\":[12],\"repayApplyResultResp\":{\"stagePlanItemList\":[{\"amount\":41202,\"stageOrderNo\":\"AS202111031052291\",\"stagePlanNo\":\"AS2021110310522911211\"}],\"reduceAmount\":0,\"repayAmount\":41202,\"updateAt\":1669883880000,\"bizSerial\":\"3132d3be-de44-484b-9d7b-8a1bde72fa07\",\"stageOrderNoList\":[\"AS202111031052291\"],\"failureAmount\":41202,\"repayTag\":\"\",\"createAt\":1669883801000,\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"cd967c57-6755-476d-9b32-c06303acd935\",\"repayWay\":\"MANUAL_DEDUCT\",\"standardCodeList\":[\"P100261\"],\"lockSerial\":\"d3cb988e-96f5-49d0-853f-8f368bae178a\",\"requestSource\":\"TCJR\",\"message\":\"余额不足\",\"successAmount\":0,\"repayApplySplit\":false,\"extInfoMap\":{\"MANUAL_DEDUCT\":\"MANUAL_DEDUCT_ALL\",\"authCode\":\"22120116364090627358126\",\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2021110310522911211\"],\"repayApplyNo\":\"d3cb988e-96f5-49d0-853f-8f368bae178a\",\"repayDetailList\":[{\"deductDesc\":\"入账失败\",\"stagePlanNo\":\"-\",\"payType\":\"DEBIT_CARD\",\"repayChannel\":\"BESTPAY\",\"deductStatus\":\"RECORD_FAILED\",\"payChannel\":\"PAYMENT\"}],\"status\":\"FAILURE\"},\"handleDesc\":\"余额不足\",\"actualAmount\":0,\"repaymentId\":\"2022120116363983478551072\",\"channel\":\"TCJR\",\"mq_request_id\":\"8948c881-0a13-42e7-9085-cd1c0be615a5\"}",
                RepayApplyResultMsg.class);
        request.setRepayDetailList(Lists.newArrayList(new PlanRepayDetail()));
        final ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("TCFQ");
        final LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        when(lendBasicService,"queryByOrderNoAndChannel",any(),any()).thenReturn(lendOrder);
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
        when(repayPlanService,"getRepayPlan",any()).thenReturn(orderInfoResp);
        handler.verifyParameter(request);
        handler.handle(request);
        handler.convertToDo(request);
        handler.convertToDto(request);
    }
}