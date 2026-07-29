package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class RepayLogServiceTest extends BaseMockTest {

    @InjectMocks
    private RepayLogService repayLogService;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private BankBizDecisionService bankBizDecisionService;
    @Mock
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Mock
    private RepayConfigs configs;

    @Test
    public void testPreRepayInfo() {

        doNothing().when(transLogService).insertSelective(any());
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(configs.getRepayBizkey()).thenReturn(new HashMap<>());

        Map<String, Object> facts = new HashMap<>();
        when(bankBizDecisionService.getBankBizDecisionByRepayTypeAndAssetId(anyString(), anyString(), anyString())).thenReturn(facts);
        doNothing().when(bizFlowFactory).createBizFlow(anyString(), anyString(), any(), any());
        RepayReq repayReq = new RepayReq();
        RepayReq.StagePlanBo stagePlan = new RepayReq.StagePlanBo();
        stagePlan.setPrincipal(100);
        stagePlan.setStageOrderNo("CH56789o");
        stagePlan.setStage(1);
        repayReq.setStagePlans(Arrays.asList(stagePlan));
        repayReq.setExt(new JSONObject());
        repayLogService.preRepayInfo(repayReq);
    }

    @Test
    public void testUpdateStagePlanWhenRepaySuccess() {


        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        DbKeyThreadlocalStore.setBankThreadLocal("AIBANK");

        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setPrincipal(100);
        stagePlan.setStageNo(1);

        repayLogService.updateStagePlanWhenRepaySuccess(true, Arrays.asList(stagePlan), new Date(), 101510);
    }

    @Test
    public void testUpdateStagePlanFundStatus() {


        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        DbKeyThreadlocalStore.setBankThreadLocal("AIBANK");

        RepayResult result = new RepayResult();
        result.setPlanNos(Arrays.asList(1));
        result.setOrderNo("CH11111");
        RepayTransBo repayTransBo = new RepayTransBo();
        RepayReq repayReq = new RepayReq();
        RepayReq.StagePlanBo stagePlan = new RepayReq.StagePlanBo();
        stagePlan.setPrincipal(100);
        stagePlan.setStageOrderNo("CH56789o");
        stagePlan.setStage(1);
        stagePlan.setTotalStage(1);
        repayReq.setStagePlans(Arrays.asList(stagePlan));
        repayReq.setExt(new JSONObject());
        repayTransBo.setRepayReq(repayReq);

        repayLogService.updateStagePlanFundStatus(result, repayTransBo);
    }

    @Test
    public void testUpdateStagePlanFundStatusToSuc() {


        doNothing().when(stagePlanService).updateStagePlanSelective(any());
        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        DbKeyThreadlocalStore.setBankThreadLocal("AIBANK");

        RepayResult result = new RepayResult();
        result.setPlanNos(Arrays.asList(1));
        result.setOrderNo("CH11111");
        RepayTransBo repayTransBo = new RepayTransBo();
        RepayReq repayReq = new RepayReq();
        RepayReq.StagePlanBo stagePlan = new RepayReq.StagePlanBo();
        stagePlan.setPrincipal(100);
        stagePlan.setStageOrderNo("CH56789o");
        stagePlan.setStage(1);
        stagePlan.setTotalStage(1);
        repayReq.setStagePlans(Arrays.asList(stagePlan));
        repayReq.setExt(new JSONObject());
        repayTransBo.setRepayReq(repayReq);

        repayLogService.updateStagePlanFundStatusToSuc(result, repayTransBo);
    }

    @Test
    public void testSysTransLogs() {
        DbKeyThreadlocalStore.setBankThreadLocal("AIBANK");
        when(transLogService.getCommonSwitch()).thenReturn(true);
        TransLog transLog = new TransLog();
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        transLog.setStageOrderNo("CH1111111");
        transLog.setBizSerial("1343567");
        when(transLogMapper.selectByExample(any())).thenReturn(Arrays.asList(transLog));
        StageOrder stageOrder = new StageOrder();
        stageOrder.setTotalStage(1);
        stageOrder.setStageOrderNo("CH11111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);
        doNothing().when(transLogService).updateByPrimaryKeySelective(any());
        when(bfFlowInfoMapper.updateByExampleSelective(any(), any())).thenReturn(1);

        repayLogService.sysTransLogs(new Date());
    }
}
