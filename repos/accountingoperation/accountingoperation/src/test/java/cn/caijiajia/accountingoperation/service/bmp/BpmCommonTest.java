package cn.caijiajia.accountingoperation.service.bmp;

import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.RefundCompensationBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductConfigBo;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.req.RefundChargeUpSubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresSubmitReq;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineReceiptHandleResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Matchers.anyString;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/15 18:42
 */
@Slf4j
public class BpmCommonTest extends BaseTestMock {

    @Spy
    private ManualDeductCommonService manualDeductCommonService;


    @Mock
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Mock
    private Configs configs;
    @Spy
    private FlowplusRpcService flowplusRpcService;

    @Mock
    private OfflineRepayService offlineRepayService;


    @Mock
    private OverFlowPaymentService overFlowPaymentService;
    public static final String PATH = "bpm";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        configs = Mockito.mock(Configs.class);
        ReflectUtil.setFieldValue(manualDeductCommonService, "configs", configs);
        ReflectUtil.setFieldValue(flowplusRpcService, "offlineRepayService", offlineRepayService);
        ReflectUtil.setFieldValue(flowplusRpcService, "personasFeignClientProxy", personasFeignClientProxy);
        ReflectUtil.setFieldValue(flowplusRpcService, "overFlowPaymentService", overFlowPaymentService);
    }



    /**
     * 构建bmp对象
     */
    @Test
    public void buildVariablestest() {
         Map<String, Object> offlineRepayCommonConfig;
         String processKey = "accountingoperation_offline_repay_flow";
         String workOrderNo = "TEST_WORK_ORDER_NO";
         String needSupervisorApprove = "YES";
        offlineRepayCommonConfig = new HashMap<>();
        offlineRepayCommonConfig.put("auditorUrl", "auditorUrl");
        offlineRepayCommonConfig.put("operatorUrl", "operatorUrl");


        Mockito.when(offlineRepayService.getCreateObjectByWorkOrderNo(anyString())).thenReturn(new OfflineReceiptHandleResp());
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        Mockito.when(personasFeignClientProxy.findPersonasInfo(anyString())).thenReturn(userApplyInfoResp);
        UserApplyInfoResp personasInfo = personasFeignClientProxy.findPersonasInfo("4ed09721-67e5-4dbd-b288-3ad6500a1293");
        Map<String, Object> variables = flowplusRpcService.buildVariables(offlineRepayCommonConfig, processKey, workOrderNo, needSupervisorApprove, personasInfo);
        Assert.assertNotNull(variables);
        Assert.assertNotNull(variables.get("dataMap"));
        Map<String, Object> dataMap = (Map<String, Object>) variables.get("dataMap");
        Assert.assertEquals(dataMap.get("uid"), "4ed09721-67e5-4dbd-b288-3ad6500a1293");
        Assert.assertEquals(dataMap.get("phone"), "17718131079");
    }

    @Test
    public void userApplyInfoRespOptionalTest() {
        RefundChargeUpSubmitReq submitReq = loadTestObj(PATH, "refundReq_single.json", RefundChargeUpSubmitReq.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overpayment.json", OverFlowPayment.class);
        Mockito.when(offlineRepayService.getCreateObjectByWorkOrderNo(anyString())).thenReturn(new OfflineReceiptHandleResp());
        Mockito.when(personasFeignClientProxy.findPersonasInfo(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.queryOverFlowPaymentBybankSerial(anyString())).thenReturn(overFlowPayment);
        Optional<UserApplyInfoResp> userApplyInfoRespOptional = flowplusRpcService.getUserApplyInfoResp(submitReq, null);
        Assert.assertTrue(userApplyInfoRespOptional.isPresent());
        Assert.assertEquals(userApplyInfoRespOptional.get().getUid(), "4ed09721-67e5-4dbd-b288-3ad6500a1293");
        Assert.assertEquals(userApplyInfoRespOptional.get().getMobile(), "17718131079");
    }

    @Test
    public void userApplyInfoRespOptionalTest2() {
        RefundChargeUpSubmitReq submitReq = loadTestObj(PATH, "compensation_refund.json", RefundChargeUpSubmitReq.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overpayment.json", OverFlowPayment.class);
        Mockito.when(offlineRepayService.getCreateObjectByWorkOrderNo(anyString())).thenReturn(new OfflineReceiptHandleResp());
        Mockito.when(personasFeignClientProxy.findPersonasInfo(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.queryOverFlowPaymentBybankSerial(anyString())).thenReturn(overFlowPayment);
        RefundCompensationBo refundCompensationBo = new RefundCompensationBo();
        refundCompensationBo.setUid("4ed09721-67e5-4dbd-b288-3ad6500a1293");
        Optional<UserApplyInfoResp> userApplyInfoRespOptional = flowplusRpcService.getUserApplyInfoResp(submitReq, Arrays.asList(refundCompensationBo));
        Assert.assertTrue(userApplyInfoRespOptional.isPresent());
        Assert.assertEquals(userApplyInfoRespOptional.get().getUid(), "4ed09721-67e5-4dbd-b288-3ad6500a1293");
        Assert.assertEquals(userApplyInfoRespOptional.get().getMobile(), "17718131079");
    }

    /**
     * repayUid 为空
     */
    @Test
    public void userApplyInfoRespOptionalTest3() {
        RefundChargeUpSubmitReq submitReq = loadTestObj(PATH, "refundReq_single.json", RefundChargeUpSubmitReq.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overpayment_no_repayUid.json", OverFlowPayment.class);
        Mockito.when(offlineRepayService.getCreateObjectByWorkOrderNo(anyString())).thenReturn(new OfflineReceiptHandleResp());
        Mockito.when(personasFeignClientProxy.findPersonasInfo(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.queryOverFlowPaymentBybankSerial(anyString())).thenReturn(overFlowPayment);
        Optional<UserApplyInfoResp> userApplyInfoRespOptional = flowplusRpcService.getUserApplyInfoResp(submitReq, null);
        Assert.assertFalse(userApplyInfoRespOptional.isPresent());
    }



}
