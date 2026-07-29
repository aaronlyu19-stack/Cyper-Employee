package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

public class XishangRepayReconServiceTest extends BaseMockTest {

    @InjectMocks
    XishangRepayReconService service;

    @Test
    public void updateReconStatus() {

        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StageOrderStatus.UNKNOWN.name());
        stageOrder.setAmount(1000);
        stageOrder.setStageOrderNo("CH111");

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH11111");
        stagePlan.setStageNo(1);
        stagePlan.setHbStatus(StageOrderStatus.PAY_OFF.name());

        when(transLogService.selectTransLogs(any())).thenReturn(null);

        doReturn(1).when(stagePlanService).updateByPrimaryKeySelective(any());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ReconConstants.TRANS_ID, "1111");
        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.name());
        jsonObject.put(ReconConstants.TRANS_AMT, 100);
        jsonObject.put(ReconConstants.STAGE_ORDER, "11111");
        jsonObject.put(ReconConstants.STAGE, 1);
        jsonObject.put(ReconConstants.RECON_TYPE, "MARGIN");
        jsonObject.put("repayMode", "1");
        Map<String, Object> map = new HashMap<>();
        map.put("reconType", "REPAY");
        map.put("bankData", jsonObject);
        map.put(ReconConstants.STAGE_ORDER, stageOrder);
        map.put(ReconConstants.DIF_DATA, "");
        map.put(ReconConstants.RECON_STATUS, "SUCCESS");
        map.put(ReconConstants.STAGE_PLAN, stagePlan);
        service.updateReconStatus(map);
    }
}