package cn.caijiajia.fundcore.service.fundcore.reconciliation.parser.ccicbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.ParseReconReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.stageplan.ReconStagePlanBo;
import cn.caijiajia.fundcore.domain.BatchJobStatus;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BatchJobStatusService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.CcicbankSyncStagePlanAnalysisService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class CcicbankStagePlanReconParserTest extends BaseMockTest {

    @InjectMocks
    CcicbankStagePlanReconParser service;
    @Mock
    private CcicbankSyncStagePlanAnalysisService ccicbankSyncStagePlanAnalysisService;
    @Mock
    private BatchJobStatusService batchJobStatusService;

    @Test
    public void parse() {
        ReconStagePlanBo planBo = new ReconStagePlanBo();
        planBo.setLoanNo("CH11");
        planBo.setStageNo(0);
        planBo.setIsClaim(true);
        planBo.setCurrentStatus(BankPlanStatusEnum.PAY_OFF);
        planBo.setComponents(Lists.newArrayList());
        planBo.setRealComponents(Lists.newArrayList());
        when(ccicbankSyncStagePlanAnalysisService.parseLine(anyString())).thenReturn(JSONObject.parseObject(JSON.toJSONString(planBo)));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH11");
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        ReconStagePlanBo reconStagePlanBo = new ReconStagePlanBo();
        stagePlan.setExtraParam(JSONObject.toJSONString(reconStagePlanBo));
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        BatchJobStatus batchJobStatus = new BatchJobStatus();
        when(batchJobStatusService.selectBatchLogByTypeAndStatusAndDate(anyString(), any(), anyString(), anyString())).thenReturn(Arrays.asList(batchJobStatus));
        when(stagePlanService.calcPlanOweComponents(anyList(), anyList())).thenReturn(null);

        when(stagePlanService.getStagePlansWithBlobs(anyString(), anyList())).thenReturn(Arrays.asList(stagePlan));
        ParseReconReq parseReconReq = new ParseReconReq();
        parseReconReq.setOriginDataLine("1|1|20220201|1|1|1|1|1|1|1|1|1|1");
        service.parse(parseReconReq);
    }
}