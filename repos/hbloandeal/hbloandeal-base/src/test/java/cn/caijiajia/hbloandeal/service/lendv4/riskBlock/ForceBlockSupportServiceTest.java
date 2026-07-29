package cn.caijiajia.hbloandeal.service.lendv4.riskBlock;

import cn.caijiajia.hbloandeal.bo.RiskForceBlockAlertV2Info;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lend.LoanAccountFunctionService;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.*;
import static org.mockito.Mockito.when;

public class ForceBlockSupportServiceTest extends BaseMockTest {

    @InjectMocks
    private ForceBlockSupportService forceBlockSupportService;

    @Mock
    private Configs configs;

    @Mock
    private LendPrepositionRecordService recordService;

    @Mock
    private LoanAccountFunctionService loanAccountFunctionService;

    @Mock
    private SwitchConfigService switchConfigService;

    @Mock
    private TnqBillClientV2 tnqBillClientV2;


    @Test
    public void defaultNoCode() {
        Map<String, String> defaultBlockedConfig = Maps.newHashMap();
        defaultBlockedConfig.put("blockTitle","提示");
        defaultBlockedConfig.put("blockMessage","您的综合评分不足，暂时无法借款。");
        when(configs.getDefaultBlockedMessage()).thenReturn(defaultBlockedConfig);
        TryLendV2Resp resp = forceBlockSupportService.defaultNoCode();
        Assert.assertEquals(resp.getNextStep(), TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP);
    }

    @Test
    public void queryOrderStatusKey() {
        Map<String, Object> orders = Maps.newHashMap();
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setAccountNo("accountNo");
        orderInfoResp.setLendStatus(StageOrderStatus.EXCEED.toString());
        orders.put("orderInfoList",orderInfoResp);
        when(loanAccountFunctionService.getOrders("uid",null,null,RISK_BLOCK_FALSE)).thenReturn(orders);
        Map<String, RiskForceBlockAlertV2Info> blockAlertInfo = Maps.newHashMap();
        blockAlertInfo.put(RISK_BLOCK_EXCEED,null);
        String result = forceBlockSupportService.queryOrderStatusKey("uid",blockAlertInfo);
        Assert.assertEquals(result, RISK_BLOCK_EXCEED);
    }

    @Test
    public void haveNotApply() {
        RiskForceBlockAlertV2Info message = new RiskForceBlockAlertV2Info();
        message.setBlockMessage(RISK_BLOCK_SYMBOL);
        message.setBlockTitle("title");
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = new
                LendMatchV2Resp.LendRiskBlockRespForLendMatch();
        lendRiskBlockResp.setRbDays(10);
        lendRiskBlockResp.setRbEdDays(2);
        TryLendV2Resp resp = forceBlockSupportService.haveNotApply(message,lendRiskBlockResp);
        Assert.assertEquals(resp.getNextStep(), TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP);
    }

    @Test
    public void confirmTip() {
        RiskForceBlockAlertV2Info message = new RiskForceBlockAlertV2Info();
        message.setButtonRedirect("setButtonRedirect");
        message.setBlockButton("setBlockButton");
        message.setBlockTitle("setBlockTitle");
        message.setBlockMessage("setBlockMessage");
        TryLendV2Resp resp = forceBlockSupportService.confirmTip(message);
        Assert.assertEquals(resp.getNextStep(), TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP);
    }

    @Test
    public void alertTip() {
        RiskForceBlockAlertV2Info message = new RiskForceBlockAlertV2Info();
        message.setBlockTitle("setBlockTitle");
        message.setBlockMessage("setBlockMessage");
        TryLendV2Resp resp = forceBlockSupportService.alertTip(message);
        Assert.assertEquals(resp.getNextStep(), TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP);
    }

    @Test
    public void queryOrderStatusNew() {
        String uid = "testUid123";
        // 注意：常量值是大写的 EXCEED 和 LENDING
        Map<String, RiskForceBlockAlertV2Info> blockAlertInfo = Maps.newHashMap();
        blockAlertInfo.put(RISK_BLOCK_EXCEED, new RiskForceBlockAlertV2Info());
        blockAlertInfo.put(RISK_BLOCK_LENDING, new RiskForceBlockAlertV2Info());
        blockAlertInfo.put(RISK_BLOCK_DEFAULT, new RiskForceBlockAlertV2Info());

        // 场景一：tnqBillClientV2 返回 null
        when(switchConfigService.timeBetterSwitch(SwitchConfigService.TB_TL_GET_STAGE_ORDERS)).thenReturn(true);
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenReturn(null);
        String result1 = forceBlockSupportService.queryOrderStatusKey(uid, blockAlertInfo);
        Assert.assertEquals(RISK_BLOCK_DEFAULT, result1);

        // 场景二：tnqBillClientV2 返回空列表
        TnqBillRespFeignV2 emptyResp = new TnqBillRespFeignV2();
        emptyResp.setLoanList(Lists.newArrayList());
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenReturn(emptyResp);
        String result2 = forceBlockSupportService.queryOrderStatusKey(uid, blockAlertInfo);
        Assert.assertEquals(RISK_BLOCK_DEFAULT, result2);

        // 场景三：用户有逾期订单
        TnqBillRespFeignV2 exceedResp = new TnqBillRespFeignV2();
        List<LoanInfoNewItemFeignV2> exceedList = Lists.newArrayList();
        LoanInfoNewItemFeignV2 exceedLoan = new LoanInfoNewItemFeignV2();
        exceedLoan.setLendStatus(StageOrderStatus.EXCEED.toString());
        exceedList.add(exceedLoan);
        exceedResp.setLoanList(exceedList);
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenReturn(exceedResp);
        String result3 = forceBlockSupportService.queryOrderStatusKey(uid, blockAlertInfo);
        Assert.assertEquals(RISK_BLOCK_EXCEED, result3);

        // 场景四：用户有在贷订单（无逾期）
        TnqBillRespFeignV2 lendingResp = new TnqBillRespFeignV2();
        List<LoanInfoNewItemFeignV2> lendingList = Lists.newArrayList();
        LoanInfoNewItemFeignV2 lendingLoan = new LoanInfoNewItemFeignV2();
        lendingLoan.setLendStatus(StageOrderStatus.LENDING.toString());
        lendingList.add(lendingLoan);
        lendingResp.setLoanList(lendingList);
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenReturn(lendingResp);
        String result4 = forceBlockSupportService.queryOrderStatusKey(uid, blockAlertInfo);
        Assert.assertEquals(RISK_BLOCK_LENDING, result4);

        // 场景五：用户既有逾期又有在贷订单（逾期优先级更高）
        TnqBillRespFeignV2 mixedResp = new TnqBillRespFeignV2();
        List<LoanInfoNewItemFeignV2> mixedList = Lists.newArrayList();
        LoanInfoNewItemFeignV2 exceedLoan2 = new LoanInfoNewItemFeignV2();
        exceedLoan2.setLendStatus(StageOrderStatus.EXCEED.toString());
        LoanInfoNewItemFeignV2 lendingLoan2 = new LoanInfoNewItemFeignV2();
        lendingLoan2.setLendStatus(StageOrderStatus.LENDING.toString());
        mixedList.add(exceedLoan2);
        mixedList.add(lendingLoan2);
        mixedResp.setLoanList(mixedList);
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenReturn(mixedResp);
        String result5 = forceBlockSupportService.queryOrderStatusKey(uid, blockAlertInfo);
        Assert.assertEquals(RISK_BLOCK_EXCEED, result5);

        // 场景六：用户订单状态不是逾期也不是在贷
        TnqBillRespFeignV2 otherResp = new TnqBillRespFeignV2();
        List<LoanInfoNewItemFeignV2> otherList = Lists.newArrayList();
        LoanInfoNewItemFeignV2 otherLoan = new LoanInfoNewItemFeignV2();
        otherLoan.setLendStatus("SETTLED");
        otherList.add(otherLoan);
        otherResp.setLoanList(otherList);
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenReturn(otherResp);
        String result6 = forceBlockSupportService.queryOrderStatusKey(uid, blockAlertInfo);
        Assert.assertEquals(RISK_BLOCK_DEFAULT, result6);

        // 场景七：blockAlertInfo 不包含 EXCEED 键
        Map<String, RiskForceBlockAlertV2Info> limitedAlertInfo = Maps.newHashMap();
        limitedAlertInfo.put(RISK_BLOCK_DEFAULT, new RiskForceBlockAlertV2Info());
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenReturn(exceedResp);
        String result7 = forceBlockSupportService.queryOrderStatusKey(uid, limitedAlertInfo);
        Assert.assertEquals(RISK_BLOCK_DEFAULT, result7);

        // 场景八：blockAlertInfo 不包含 LENDING 键
        Map<String, RiskForceBlockAlertV2Info> limitedAlertInfo2 = Maps.newHashMap();
        limitedAlertInfo2.put(RISK_BLOCK_DEFAULT, new RiskForceBlockAlertV2Info());
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenReturn(lendingResp);
        String result8 = forceBlockSupportService.queryOrderStatusKey(uid, limitedAlertInfo2);
        Assert.assertEquals(RISK_BLOCK_DEFAULT, result8);

        // 场景九：调用 tnqBillClientV2 抛出异常
        when(tnqBillClientV2.tnqBillV2(org.mockito.Mockito.any())).thenThrow(new RuntimeException("Test Exception"));
        String result9 = forceBlockSupportService.queryOrderStatusKey(uid, blockAlertInfo);
        Assert.assertEquals(RISK_BLOCK_DEFAULT, result9);
    }
}