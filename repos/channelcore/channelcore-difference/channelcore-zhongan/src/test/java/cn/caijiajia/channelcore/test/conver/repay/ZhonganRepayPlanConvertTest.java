package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhongan.conver.repay.ZhonganRepayPlanConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganRepayPlanConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganRepayPlanConvert zhonganRepayPlanConvert;

    @Mock
    private ILendBasicService lendBasicService;

    @Test
    public void convertorToRequest() {
        zhonganRepayPlanConvert.convertorToRequest("{\"apiName\":\"repayPlanQuery\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 19:45:29\",\"loanOuterNo\":\"HBJDZADPA20992561720220518114534168\",\"reqNo\":\"669588e3-90d8-4a91-aa5b-b73188690d88\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_209925617\"} ");
    }


    @Test
    public void convertorToReques01t() throws Exception{

        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);
        zhonganRepayPlanConvert.convertorToRequest("{\"apiName\":\"repayPlanQuery\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 19:45:29\",\"loanOuterNo\":\"HBJDZADPA20992561720220518114534168\",\"reqNo\":\"669588e3-90d8-4a91-aa5b-b73188690d88\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_209925617\"} ");
    }

    @Test
    public void convertToDto() {
        RepayPlanResponse repayPlanResponse =new RepayPlanResponse();

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> repayPlans = new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setStageNo(2);
        orderPlanResp.setRepaymentDate(DateUtil.getNewDate());
        orderPlanResp.setAmount(212);
        orderPlanResp.setPrincipal(21);
        orderPlanResp.setFee(21);
        orderPlanResp.setWarrantyFee(212);
        orderPlanResp.setLeftWarrantyFee(121);
        orderPlanResp.setInterest(21);
        orderPlanResp.setLateFee(21);
        orderPlanResp.setPrepaymentFee(21);
        orderPlanResp.setPrincipal(21);
        orderPlanResp.setLeftPrincipal(212);
        orderPlanResp.setFee(21);
        orderPlanResp.setLateFee(21);
        orderPlanResp.setLeftLateFee(212);
        orderPlanResp.setLeftInterest(21);
        orderPlanResp.setLeftPrepaymentFee(21);
        orderPlanResp.setLeftFee(21);

        repayPlans.add(orderPlanResp);
        orderInfoResp.setPlans(repayPlans);

        orderInfoResp.setLendTime(DateUtil.getNewDate());

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceData",orderInfoResp);



        zhonganRepayPlanConvert.convertToDto(repayPlanResponse);
    }


}