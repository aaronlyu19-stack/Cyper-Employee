package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.srcb;

import cn.caijiajia.accountsettlement.common.constant.ReconStatusEnum;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;


public class SrcbRepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    private SrcbRepayReconService service;

    @Test
    public void testGetBank() {
        BankEnum bank = service.getBank();
    }

    @Test
    public void testUpdateReconStatus() {
        Map<String, Object> map = new HashMap<>();
        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        map.put(ReconConstants.TRANS_LOG_LIST,transLog);
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "N");
        bankData.put("repayStage", "1");
        bankData.put("loanNo", "1");
        map.put(ReconConstants.BANK_DATA, bankData);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_DATE,"2020-11-12");
        jsonObject.put("repayMode","N");
        jsonObject.put("loanNo","loanNo");
        jsonObject.put("repayStage",3);
        Mockito.doReturn(1).when(transLogMapper).updateByPrimaryKeySelective(new TransLog());

        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        when(stagePlanService.getStagePlanByLoanReceiptNo(anyString(),anyInt())).thenReturn(stagePlan);

        doNothing().when(stagePlanService).updateByPrimaryKey(any());
        service.updateReconStatus(map);
    }

    @Test
    public void testUpdateReconStatus2() {
        Map<String, Object> map = new HashMap<>();
        TransLog transLog = new TransLog();
        transLog.setTransSerial("11111");
        transLog.setBeginStage(1);
        transLog.setEndStage(1);
        map.put(ReconConstants.TRANS_LOG_LIST,transLog);
        map.put(ReconConstants.RECON_STATUS, ReconStatusEnum.DONE);
        JSONObject bankData = new JSONObject();
        bankData.put("transId", "11");
        bankData.put("repayMode", "S");
        map.put(ReconConstants.BANK_DATA, bankData);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_DATE,"2020-11-12");
        jsonObject.put("repayMode","N");
        jsonObject.put("loanNo","loanNo");
        jsonObject.put("repayStage",3);
        Mockito.doReturn(1).when(transLogMapper).updateByPrimaryKeySelective(new TransLog());

        doNothing().when(transLogService).updateByPrimaryKeySelective(any());

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        when(stagePlanService.getStagePlansWithBlobs(anyString(),anyList())).thenReturn(Arrays.asList(stagePlan));
        doNothing().when(stagePlanService).updateByPrimaryKey(any());
        service.updateReconStatus(map);
    }

}