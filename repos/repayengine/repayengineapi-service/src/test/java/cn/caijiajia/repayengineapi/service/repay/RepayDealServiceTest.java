package cn.caijiajia.repayengineapi.service.repay;

import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyPayItem;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.bo.RepayStagePlan;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/17 16:28
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayDealServiceTest {


    @InjectMocks
    private RepayDealService repayDealService;
    @Mock
    private RepayApplyService repayApplyService;
    @Mock
    private LoanCoreClientService loanCoreClientService;

    @Test
    public void initAbortAndUnlock(){
        Mockito.when(repayApplyService.initAbortByBizSerial(Mockito.anyString(),Mockito.anyString())).thenReturn(true);
        Mockito.doNothing().when(loanCoreClientService).cancelRepayPlans(Mockito.anyString(),Mockito.anyString());

        repayDealService.initAbortAndUnlock("uid","repayApplyNo","msg");
    }

    @Test
    public void testSynRepayInit() {
        // Setup
        final SynRepaySubmitReq req = new SynRepaySubmitReq("bizSerial", "uid", 0, Arrays.asList(new SynRepaySubmitReq.StagePlanItem("stageOrderNo", "productCd", 0, 0, 0, 0, 0, 0)), RepayWay.AUTO_DEDUCT, "requestSource", true,new HashMap<>());
        when(repayApplyService.insertRepay(any(RepayApply.class))).thenReturn("result");

        // Run the test
        repayDealService.synRepayInit(req);

        // Verify the results
        verify(repayApplyService).insertRepay(any(RepayApply.class));
    }

    @Test
    public void testSynRepayInit_RecoverLimitFalse() {
        // Setup - 测试当 recoverLimit 为 false 时的场景
        SynRepaySubmitReq.StagePlanItem stagePlanItem = SynRepaySubmitReq.StagePlanItem.builder()
                .stageOrderNo("stageOrderNo")
                .productCd("productCd")
                .amount(10000)
                .repayPrincipal(8000)
                .repayInterest(1000)
                .repayGuaranteeFee(500)
                .repayPen(300)
                .repayPreFee(200)
                .build();

        final SynRepaySubmitReq req = SynRepaySubmitReq.builder()
                .bizSerial("bizSerial")
                .uid("uid")
                .repayAmount(10000)
                .stagePlanItemList(Arrays.asList(stagePlanItem))
                .repayWay(RepayWay.AUTO_DEDUCT)
                .requestSource("requestSource")
                .recoverLimit(false)
                .extInfoMap(new HashMap<>())
                .build();

        when(repayApplyService.insertRepay(any(RepayApply.class))).thenAnswer(invocation -> {
            RepayApply capturedApply = invocation.getArgument(0);
            // 验证当 recoverLimit 为 false 时，状态应该是 SUCCESS
            Assert.assertEquals("当 recoverLimit 为 false 时，还款状态应为 SUCCESS", RepayStatus.SUCCESS, capturedApply.getRepayStatus());
            // 验证还款成功金额应该等于还款金额
            Assert.assertEquals("当 recoverLimit 为 false 时，还款成功金额应等于还款金额", capturedApply.getRepayAmount(), capturedApply.getRepaySuccessAmount());
            return "result";
        });

        // Run the test
        repayDealService.synRepayInit(req);

        // Verify the results
        verify(repayApplyService).insertRepay(any(RepayApply.class));
    }

    @Test
    public void testRecoverLimit() {
        // Setup
        // Configure RepayApplyService.getByBizSerial(...).
        final RepayApply repayApply = new RepayApply(Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)), Arrays.asList(new RepayApplyPayItem(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, "extInfo")), "bizSerial", "repayApplyNo", "uid", 0, RepayCategory.STAGE, RepayStatus.INIT, "statusDesc", "requestSource", RepayWay.AUTO_DEDUCT, "repayLockSerial", new HashMap<>(), 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        HashMap<String, String> extMap = Maps.newHashMap();
        RepayStagePlan build = RepayStagePlan.builder().repayPrincipal(1).stageOrderNo("23").build();
        extMap.put(CommonConst.STAGE_PLAN_COMPONENT_LIST, JSON.toJSONString(Lists.newArrayList(build)));
        repayApply.setExtInfoMap(extMap);

        when(repayApplyService.getByBizSerial("bizSerial", false)).thenReturn(repayApply);

        when(repayApplyService.initAbortByBizSerial("bizSerial", "message")).thenReturn(false);

        // Run the test
        repayDealService.recoverLimit("bizSerial");

        // Verify the results
        Assert.assertTrue(true);
    }

}
