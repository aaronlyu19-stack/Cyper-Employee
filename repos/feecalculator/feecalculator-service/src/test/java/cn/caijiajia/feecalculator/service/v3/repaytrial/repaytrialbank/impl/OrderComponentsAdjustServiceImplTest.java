package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.v3.methord.impl.*;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/18 19:49
 */
public class OrderComponentsAdjustServiceImplTest extends CommonBaseTest{
    @InjectMocks
    OrderComponentsAdjustServiceImpl orderComponentsAdjustService;
    @Spy
    private EarlySettleTrialByAprImpl earlySettleTrialByApr;

    @Spy
    private EarlySettleTrialByDayImpl earlySettleTrialByDay;

    @Spy
    private EarlySettleTrialByFullImpl earlySettleTrialByFull;

    @Spy
    private EarlySettleTrialByIrrImpl earlySettleTrialByIrr;

    @Spy
    private EarlySettleTrialByTacImpl earlySettleTrialByTac;

    public static final String  COMMON_REPAY_TRIAL = "repaytrialbank";

    @Test
    public void doStrategy() {
        OrderBo orderBo = loadTestObj(COMMON_REPAY_TRIAL, "order_bo_income_adjust_amount2.json", OrderBo.class);
        orderComponentsAdjustService.doComponentsAdjust( orderBo, 200, new Date(), false,new ArrayList<>());
    }

}