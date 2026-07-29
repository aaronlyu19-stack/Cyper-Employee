package cn.caijiajia.repayengine.service.repay.repaytrialformer;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.couponfront.common.constant.enums.CouponStatusEnum;
import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.constant.RepayTxnModel;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepaySubComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialRespV3;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/03/05 17:04
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayTrialV3ToolTest {

    @InjectMocks
    private RepayTrialV3Tool repayTrialV3Tool;

    @Test
    public void checkRechargeType(){
        //为空的场景
        repayTrialV3Tool.checkRechargeType("");
        //全回灌的场景
        repayTrialV3Tool.checkRechargeType("ALL_RECHARGE");
        //本息回灌的场景
        repayTrialV3Tool.checkRechargeType("PF_RECHARGE");
        //正常非回灌场景
        repayTrialV3Tool.checkRechargeType("NORMAL");
    }

    @Test
    public void assembleBankStagePlansV3(){
        //入参为试算对象的场景
        repayTrialV3Tool.assembleBankStagePlansV3(CommonRepayTrialResp.builder().build());
        //入参为List的场景
        repayTrialV3Tool.assembleBankStagePlansV3(Lists.newArrayList());
    }

    @Test
    public void testConvert2RepayTrialResp() {
        // Setup
        final RepayTrialRespV3 repayTrialRespV3 = new RepayTrialRespV3("uid", "bizSerial", 0, 0, 0, 0, Arrays.asList(new OrderRepayTrial("stageOrderNo", 0, "assetBank", "assetId", "fundTag", RepayTxnModel.EARLY_SINGLE_FULL, "rechargeType", EarlySettleTypeEnum.PRINCIPAL_AND_FEE_EARLY_SETTLE, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "loanSubject", Arrays.asList(new OrderRepayTrial.StageRepayTrial("stageOrderNo", "stagePlanNo", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "billNo", false, 0, 0, Arrays.asList(new RepayComponentInfo(ComponentsEnum.PRINCIPAL, 0, 0, 0, 0)), Arrays.asList(new RepaySubComponentInfo(SubComponentsEnum.WARRANTY_FEE_IN, 0)), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "repayScene", "rechargeType")))), Arrays.asList(Arrays.asList(new RepayTrialRespV3.PaymentType(PayType.TOUTIAO_PAY, 0, "paymentId"))), Arrays.asList(new CouponVerifyResp.CouponVerify(new Coupon(CouponTypeEnum.NONE, 0, "couponId", "useConditions", new HashMap<>(), "applyToApp"), CouponStatusEnum.NOT_AVAILABLE)));

        // Run the test
        final RepayTrialResp result = repayTrialV3Tool.convert2RepayTrialResp(repayTrialRespV3);

        // Verify the results
        Assert.assertNotNull(result);
    }
}
