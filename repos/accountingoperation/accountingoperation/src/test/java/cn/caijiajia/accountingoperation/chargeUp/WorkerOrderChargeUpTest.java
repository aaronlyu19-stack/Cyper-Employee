package cn.caijiajia.accountingoperation.chargeUp;

import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpRecordReqBO;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.hutool.core.util.ReflectUtil;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Matchers.anyString;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 10:33
 */

@Slf4j
public class WorkerOrderChargeUpTest extends BaseTestMock {



    @Mock
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Mock
    private Configs configs;

    @Mock
    private OfflineRepayService offlineRepayService;


    @Mock
    private OverFlowPaymentService overFlowPaymentService;

    @Spy
    private ChargeUpService chargeUpService;
    public static final String PATH = "chargeUp";
    @Mock
    private TnqBillClientProxy tnqBillClientProxy;
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        configs = Mockito.mock(Configs.class);
        ReflectUtil.setFieldValue(chargeUpService, "configs", configs);
        ReflectUtil.setFieldValue(chargeUpService, "personasFeignClientProxy", personasFeignClientProxy);
        ReflectUtil.setFieldValue(chargeUpService, "overFlowPaymentService", overFlowPaymentService);
        ReflectUtil.setFieldValue(chargeUpService, "tnqBillClientProxy", tnqBillClientProxy);
    }


    /**
     * 挂帐中校验
     */
    @Test
    public void userApplyInfoRespOptionalTest() {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = loadTestObj(PATH, "editChargeUpReq_worker.json", EditChargeUpRecordReqBO.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overpayment_charge_up_doing.json", OverFlowPayment.class);
        Mockito.when(personasFeignClientProxy.findPersonas(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.getOverFlowPaymentByBankSerial(anyString())).thenReturn(overFlowPayment);
        Assert.assertThrows("挂帐中校验", CjjClientException.class,()->chargeUpService.handleByScene(editChargeUpRecordReqBO, overFlowPayment));

    }

    /**
     * 流水金额> 0
     */
    @Test
    public void userApplyInfoRespOptionalTest2() {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = loadTestObj(PATH, "editChargeUpReq_worker.json", EditChargeUpRecordReqBO.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overpayment_charge_up_zero.json", OverFlowPayment.class);
        Mockito.when(personasFeignClientProxy.findPersonas(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.getOverFlowPaymentByBankSerial(anyString())).thenReturn(overFlowPayment);
        Assert.assertThrows("溢缴款必须大于0", CjjClientException.class,()->chargeUpService.handleByScene(editChargeUpRecordReqBO, overFlowPayment));

    }

    /**
     * 有repayorder 初始化，报错
     */
    @Test
    public void userApplyInfoRespOptionalTest4() {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = loadTestObj(PATH, "editChargeUpReq_worker_init.json", EditChargeUpRecordReqBO.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        LoanInfoNewItemFeign loanInfoNewItemFeign = loadTestObj(PATH, "order.json", LoanInfoNewItemFeign.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overpayment_charge_up_repayorder.json", OverFlowPayment.class);
        Mockito.when(personasFeignClientProxy.findPersonas(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.getOverFlowPaymentByBankSerial(anyString())).thenReturn(overFlowPayment);
        Mockito.when(tnqBillClientProxy.findByBill(anyString(),any())).thenReturn(loanInfoNewItemFeign);
        Assert.assertThrows("该流水摘要存在订单号，不支持初始化该笔流水备注", CjjClientException.class,()->chargeUpService.handleByScene(editChargeUpRecordReqBO, overFlowPayment));

    }



    /**
     * 有repayorder phone，非本人报错
     */
    @Test
    public void userApplyInfoRespOptionalTest5() {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = loadTestObj(PATH, "editChargeUpReq_worker.json", EditChargeUpRecordReqBO.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        UserApplyInfoResp userApplyInfoResp2 = loadTestObj(PATH, "cus.json", UserApplyInfoResp.class);
        CustomerInfoRes cus = loadTestObj(PATH, "person_info2.json", CustomerInfoRes.class);
        LoanInfoNewItemFeign loanInfoNewItemFeign = loadTestObj(PATH, "order.json", LoanInfoNewItemFeign.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overpayment_charge_up_repayorder.json", OverFlowPayment.class);
        Mockito.when(personasFeignClientProxy.findPersonas(Mockito.matches("3b23de74-9c1a-45cb-9347-d35e09d7c228"))).thenReturn(userApplyInfoResp);
        Mockito.when(personasFeignClientProxy.findPersonas(Mockito.matches("4ed09721-67e5-4dbd-b288-3ad6500a1293"))).thenReturn(userApplyInfoResp2);
        Mockito.when(overFlowPaymentService.getOverFlowPaymentByBankSerial(anyString())).thenReturn(overFlowPayment);
        Mockito.when(overFlowPaymentService.getUidByStrAndType(anyString(), any())).thenReturn(cus);
        Mockito.when(tnqBillClientProxy.findByBill(anyString(),any())).thenReturn(loanInfoNewItemFeign);
        Assert.assertThrows("该流水摘要存在订单号，不支持初始化该笔流水备注", CjjClientException.class,()->chargeUpService.handleByScene(editChargeUpRecordReqBO, overFlowPayment));

    }
    /**
     * 正常
     */
    @Test
    public void userApplyInfoRespOptionalTest3() {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = loadTestObj(PATH, "editChargeUpReq.json", EditChargeUpRecordReqBO.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overPayment_3.json", OverFlowPayment.class);
        Mockito.when(personasFeignClientProxy.findPersonas(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.getOverFlowPaymentByBankSerial(anyString())).thenReturn(overFlowPayment);
        chargeUpService.handleByScene(editChargeUpRecordReqBO, overFlowPayment);
        Assert.assertEquals(ParameterThreadLocal.getName(), ChargeUpRequestSceneEnum.ONLINE_ROBOT.name());
    }



}