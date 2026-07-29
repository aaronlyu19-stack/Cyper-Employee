package cn.caijiajia.fundcore.service.fundcore.reconciliation.repayrecon;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.bo.StageOrder;
import cn.caijiajia.fundrecon.bo.StagePlan;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.fundrecon.service.database.IStagePlanAdapterService;
import cn.caijiajia.fundrecon.service.recon.verify.repay.contrast.impl.DefaultRepayConstrastService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class LightFundRepayConstrastServiceTest extends BaseMockTest {

    @InjectMocks
    LightFundRepayConstrastService service;
    @Mock
    private DefaultRepayConstrastService defaultRepayConstrastService;
    @Mock
    private IStageOrderAdapterService stageOrderAdapterService;
    @Mock
    private IStagePlanAdapterService stagePlanAdapterService;

    @Test
    public void isHbDropped() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH11");
        stageOrder.setTotalStage(3);
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stageOrderAdapterService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setPrincipal(100);
        stagePlan.setInterest(0);
        stagePlan.setTotalAmount(100);
        stagePlan.setStageNo(3);
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stagePlanAdapterService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);
        doNothing().when(stagePlanAdapterService).updateByPrimaryKeySelective(any());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, "SUCCESS");
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        RepayReconInfo repayReconInfo = new RepayReconInfo();
        repayReconInfo.setTransId("CH11");
        repayReconInfo.setTotalAmount(new BigDecimal("100"));
        repayReconInfo.setStage("1");
        service.isHbDropped(map, new ReconCounts(),repayReconInfo);
    }

    @Test
    public void isHbDropped1() {
        when(stageOrderAdapterService.getStageOrderLoanReceiptNo(anyString())).thenReturn(null);
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, "SUCCESS");
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        RepayReconInfo repayReconInfo = new RepayReconInfo();
        repayReconInfo.setTransId("CH11");
        repayReconInfo.setTotalAmount(new BigDecimal("100"));
        repayReconInfo.setStage("1");
        service.isHbDropped(map, new ReconCounts(),repayReconInfo);
    }
}