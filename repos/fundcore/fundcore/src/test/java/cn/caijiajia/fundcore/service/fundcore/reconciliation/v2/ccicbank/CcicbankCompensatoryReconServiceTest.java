package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.ccicbank;

import cn.caijiajia.accountsettlement.common.constant.ReconStatusEnum;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.stageplan.ReconStagePlanBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class CcicbankCompensatoryReconServiceTest extends BaseMockTest {
    @InjectMocks
    CcicbankCompensatoryReconService service;
    @Mock
    private BankDockingProducer bankDockingProducer;
    @Mock
    private ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Mock
    private ReconciliationSummaryMapper reconciliationSummaryMapper;


    @Test
    public void testIsHbDropped() {

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        Map<String, Object> map = new HashMap<>();
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("repayNo", "1");
        bankData.put("loanNo", "1");
        bankData.put("stage", "1");
        bankData.put("transAmt", "100");
        bankData.put("transDate", "2022-02-02");
        bankData.put("reconType", ReconType.MARGIN.name());
        bankData.put("transStatus", TransResultStatus.SUCCESS.name());
        map.put(ReconConstants.BANK_DATA, bankData);
        ReconStagePlanBo reconStagePlanBo = new ReconStagePlanBo();
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.FEE.name());
        balanceItem.setAmount(0);
        reconStagePlanBo.setComponents(Arrays.asList(balanceItem));

        bankData.put("stagePlan", JSON.toJSONString(reconStagePlanBo));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFundStatus(PlanStatusEnum.LENDING.name());
        stagePlan.setFundPreStatus("CLAIM");
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());
        service.isHbDropped(map, new ReconCounts());
    }
}