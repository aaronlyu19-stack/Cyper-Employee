package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.config.XdUnsecuredPayChannelResolver;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repay.process.heavyasset.RepayApplyBizFlowPH160090ServiceImpl;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/08/20 14:15
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyBizFlowPH160090ServiceImplTest {

    @InjectMocks
    private RepayApplyBizFlowPH160090ServiceImpl repayApplyBizFlowPH160090Service;
    @Mock
    private IDeductBillService deductBillService;
    @Mock
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Mock
    private GrayApiConfigs grayApiConfigs;
    @Mock
    private XdUnsecuredPayChannelResolver xdUnsecuredPayChannelResolver;


    @Test
    public void jTest(){
        Mockito.when(deductBillService.getByRepaymentBillNo(Mockito.any())).thenReturn(Lists.newArrayList(DeductBill.builder().deductBillNo("234234").build()));
        Mockito.doNothing().when(repayFlowTraceProxy).applyDeductBill(Mockito.any());
        repayApplyBizFlowPH160090Service.process(RepayApplyContext.builder().bo(RepayApplyBo.builder().currentRepaymentBillNo("11111111111")
                .repaymentBillList(Lists.newArrayList(BaseRepaymentBill.builder().repaymentBillNo("11111111111").build())).build()).build());

    }

    @Test
    public void shouldPersistConfiguredPaymentChannelForXdUnsecuredOnlineRepay() {
        DeductBill deductBill = buildDeductBill(PayType.DEBIT_CARD);
        RepayApplyContext context = buildContext(deductBill);
        Mockito.when(deductBillService.getByRepaymentBillNo("REPAY_BILL_001"))
                .thenReturn(Collections.emptyList());
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Collections.singletonList("XD_ASSET"));
        Mockito.when(xdUnsecuredPayChannelResolver.resolvePayChannel("BIZ_CODE"))
                .thenReturn(PayChannel.PAYMENT);

        repayApplyBizFlowPH160090Service.process(context);

        Mockito.verify(deductBillService).batchSaveDeductBill(
                Mockito.argThat(list -> list.size() == 1
                        && PayChannel.PAYMENT == list.get(0).getPayChannel()),
                Mockito.anyString());
    }

    @Test
    public void shouldKeepOriginalPayChannelForXdUnsecuredOfflineRepay() {
        DeductBill deductBill = buildDeductBill(PayType.AO_OFFLINE_PAY);
        deductBill.setPayChannel(PayChannel.PARTNER);
        RepayApplyContext context = buildContext(deductBill);
        Mockito.when(deductBillService.getByRepaymentBillNo("REPAY_BILL_001"))
                .thenReturn(Collections.emptyList());
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Collections.singletonList("XD_ASSET"));

        repayApplyBizFlowPH160090Service.process(context);

        Mockito.verify(deductBillService).batchSaveDeductBill(
                Mockito.argThat(list -> PayChannel.PARTNER == list.get(0).getPayChannel()),
                Mockito.anyString());
        Mockito.verifyNoMoreInteractions(xdUnsecuredPayChannelResolver);
    }

    @Test(expected = CjjServerException.class)
    public void shouldFailBeforePersistWhenXdUnsecuredBizCodeIsNotConfigured() {
        DeductBill deductBill = buildDeductBill(PayType.DEBIT_CARD);
        RepayApplyContext context = buildContext(deductBill);
        Mockito.when(deductBillService.getByRepaymentBillNo("REPAY_BILL_001"))
                .thenReturn(Collections.emptyList());
        Mockito.when(grayApiConfigs.getXdUnsecuredAssetList())
                .thenReturn(Collections.singletonList("XD_ASSET"));

        repayApplyBizFlowPH160090Service.process(context);
    }

    private DeductBill buildDeductBill(PayType payType) {
        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setAssetId("XD_ASSET");
        extInfo.setBizCode("BIZ_CODE");
        DeductBill deductBill = DeductBill.builder()
                .deductAmount(100)
                .payType(payType)
                .payChannel(PayChannel.DOCKING)
                .build();
        deductBill.setExtInfo(extInfo);
        return deductBill;
    }

    private RepayApplyContext buildContext(DeductBill deductBill) {
        BaseRepaymentBill repaymentBill = BaseRepaymentBill.builder()
                .repaymentBillNo("REPAY_BILL_001")
                .repayAmount(100)
                .build();
        RepayApplyBo repayApplyBo = RepayApplyBo.builder()
                .currentRepaymentBillNo("REPAY_BILL_001")
                .currentDeductBillList(Collections.singletonList(deductBill))
                .repaymentBillList(Collections.singletonList(repaymentBill))
                .build();
        return RepayApplyContext.builder().bo(repayApplyBo).build();
    }
}
