package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.joda.time.DateTime;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.when;

public class XwyhRepayChannelCustomTest extends BaseMockTest {

    @InjectMocks
    private XwyhRepayChannelCustom custom;

    @Mock
    private ValidationLogService validationLogService;

    @Mock
    private RepayConfigs repayConfigs;

    @Mock
    private CommonService commonService;


    @Test
    public void testGetRepayChannel() {
        PreRepayReq preRepayReq = PreRepayReq.builder().uid("uid").cardNo("no").build();
        Map<String, Integer> resultMap = new HashMap<>();
        ValidationLog validationLog = new ValidationLog();
        validationLog.setBankName(BankEnum.XWYH.toString());
        when(validationLogService.queryValidationLog(preRepayReq.getUid(), preRepayReq.getCardNo())).thenReturn(null);
        Map<String, List<String>> map= new HashMap<>();
        map.put(BankEnum.XWYH.toString(), Arrays.asList(BankEnum.XWYH.toString()));
        when(repayConfigs.getRepayCardLimit()).thenReturn(map);

        RepayChannelEnum channel = custom.getRepayChannel(preRepayReq, resultMap);
        Assert.assertEquals(channel,RepayChannelEnum.PAYMENT);

        when(validationLogService.queryValidationLog(preRepayReq.getUid(), preRepayReq.getCardNo())).thenReturn(validationLog);
        RepayChannelEnum result = custom.getRepayChannel(preRepayReq, resultMap);
        Assert.assertEquals(result,RepayChannelEnum.PAYMENT);

    }


    @Test
    public void testCheckRepayCard() {
        PreRepayReq preRepayReq = PreRepayReq.builder().uid("uid").cardNo("no").build();
        Map<String, Integer> resultMap = new HashMap<>();
        ValidationLog validationLog = new ValidationLog();
        validationLog.setBankName(BankEnum.XWYH.toString());
        when(validationLogService.queryValidationLog(preRepayReq.getUid(), preRepayReq.getCardNo())).thenReturn(null);
        Map<String, List<String>> map= new HashMap<>();
//        map.put(BankEnum.XWYH.toString(), Arrays.asList(BankEnum.XWYH.toString()));
        when(repayConfigs.getRepayCardLimit()).thenReturn(map);

        List<RepayReq.StagePlanBo> list = new ArrayList<>();
        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder().stageOrderNo("test").build();
        list.add(stagePlanBo);
        TransLogExample transLogExample = new TransLogExample();
        preRepayReq.setStagePlans(list);

//        when(transLogMapper.selectByExample(transLogExample)).thenReturn(null);

        custom.getRepayChannel(preRepayReq, resultMap);

        List<TransLog> transLogs = new ArrayList<>();
        TransLog transLog = new TransLog();
        transLog.setMessage("message");
        transLogs.add(transLog);
//        when(transLogMapper.selectByExample(transLogExample)).thenReturn(transLogs);
        custom.getRepayChannel(preRepayReq,resultMap);
    }

    @Test
    public void testCheckRepayFailureTimesByCardNo() {
    }

    @Test
    public void testCheckOverdueButNotMark() {
        PreRepayReq preRepayReq = PreRepayReq.builder().uid("uid").cardNo("no").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().build())).build();
        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlans.add(stagePlan);

        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.OVERDUE.toString(),1);

        when(stagePlanService.getStagePlans(anyList())).thenReturn(stagePlans);

        custom.checkOverdueButNotMark(preRepayReq,resultMap);
        List<StagePlan> plans = new ArrayList<>();
        stagePlan.setRepayDate(new DateTime(new Date()).minusDays(5).toDate());
        plans.add(stagePlan);
        RepayChannelEnum result2 = custom.checkOverdueButNotMark(preRepayReq,resultMap);
        Assert.assertEquals(result2,RepayChannelEnum.PAYMENT);
    }

    @Test
    public void testCheckInSpecificDarkPeriod() {
        when(commonService.inSpecificDarkPeriod(BankEnum.XWYH.toString(), BizSupportEnum.REPAY.toString())).thenReturn(true);
        RepayChannelEnum result01 = custom.checkInSpecificDarkPeriod();
        Assert.assertEquals(result01,RepayChannelEnum.PAYMENT);

        when(commonService.inSpecificDarkPeriod(BankEnum.XWYH.toString(), BizSupportEnum.REPAY.toString())).thenReturn(false);
        RepayChannelEnum result02 = custom.checkInSpecificDarkPeriod();
        Assert.assertNull(result02);
    }
}