package cn.caijiajia.fundcore.service.fundcore.batch.xmgj;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class XmgjbankRepaySuccessServiceTest extends BaseMockTest {

    @InjectMocks
    XmgjbankRepaySuccessService service;
    @Mock
    private RepayConfigs repayConfigs;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void doAfterStagePlanPayOff() {

        Map<String, Integer> fundcoreRepayGracePeriod = Maps.newHashMap();
        fundcoreRepayGracePeriod.put(BankEnum.SRCBANK.name(), 10);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);

        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 5));
        stagePlan.setTotalStage(1);
        stagePlans.add(stagePlan);

        when(stagePlanService.getStagePlans(any(),anyList())).thenReturn(stagePlans);

        when(stagePlanMapper.selectByExample(any())).thenReturn(stagePlans);

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        doNothing().when(transLogService).insertSelective(any());

        TransLog transLog = new TransLog();
        transLog.setBeginStage(1);
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));

        Map<String, String> bizKeyMap = new HashMap<>();
        when(repayConfigs.getRepayBizkey()).thenReturn(bizKeyMap);

        Mockito.doNothing().when(bizFlowFactory).createBizFlow(Mockito.anyString(), Mockito.anyString(), Mockito.anyMap(), Mockito.any(RepayTransBo.class));

        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("CH111");
        repaySuccessInfo.setStageList(Arrays.asList(1, 2));
        repaySuccessInfo.setBank(BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));

        service.doAfterStagePlanPayOff(repaySuccessInfo);
    }
}