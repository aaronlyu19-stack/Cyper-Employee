package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.heavyasset.RepayApplyBizFlowPH170120ServiceImpl;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/08/20 14:24
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyBizFlowPH170120ServiceImplTest {
    @InjectMocks
    private RepayApplyBizFlowPH170120ServiceImpl repayApplyBizFlowPH170120Service;
    @Mock
    private IDeductBillService deductBillService;


    @Test
    public void jTest(){
        Mockito.when(deductBillService.getByRepaymentBillNo(Mockito.any())).thenReturn(Lists.newArrayList(DeductBill.builder().deductBillNo("234234").build()));
        repayApplyBizFlowPH170120Service.process(RepayApplyContext.builder().bo(RepayApplyBo.builder().currentRepaymentBillNo("11111111111")
                .repaymentBillList(Lists.newArrayList(BaseRepaymentBill.builder().repaymentBillNo("11111111111").build())).build()).build());

    }
}
