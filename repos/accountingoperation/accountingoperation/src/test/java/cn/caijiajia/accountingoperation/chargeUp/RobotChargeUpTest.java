package cn.caijiajia.accountingoperation.chargeUp;

import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpRecordReqBO;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.hutool.core.util.ReflectUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import static org.mockito.Matchers.anyString;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 10:33
 */

@Slf4j
public class RobotChargeUpTest extends BaseTestMock {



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

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        configs = Mockito.mock(Configs.class);
        ReflectUtil.setFieldValue(chargeUpService, "configs", configs);
        ReflectUtil.setFieldValue(chargeUpService, "personasFeignClientProxy", personasFeignClientProxy);
        ReflectUtil.setFieldValue(chargeUpService, "overFlowPaymentService", overFlowPaymentService);
    }


    /**
     * 非本人操作校验
     */
    @Test
    public void userApplyInfoRespOptionalTest() {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = loadTestObj(PATH, "editChargeUpReq.json", EditChargeUpRecordReqBO.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overpayment.json", OverFlowPayment.class);
        Mockito.when(personasFeignClientProxy.findPersonas(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.getOverFlowPaymentByBankSerial(anyString())).thenReturn(overFlowPayment);
        Assert.assertThrows("只支持本人修改银行流水信息", AbstractMethodError.class,()->chargeUpService.handleByScene(editChargeUpRecordReqBO, overFlowPayment));

    }

    /**
     * 校验挂帐状态
     */
    @Test
    public void userApplyInfoRespOptionalTest2() {
        EditChargeUpRecordReqBO editChargeUpRecordReqBO = loadTestObj(PATH, "editChargeUpReq.json", EditChargeUpRecordReqBO.class);
        UserApplyInfoResp userApplyInfoResp = loadTestObj(PATH, "person_info.json", UserApplyInfoResp.class);
        OverFlowPayment overFlowPayment = loadTestObj(PATH, "overPayment_2.json", OverFlowPayment.class);
        Mockito.when(personasFeignClientProxy.findPersonas(anyString())).thenReturn(userApplyInfoResp);
        Mockito.when(overFlowPaymentService.getOverFlowPaymentByBankSerial(anyString())).thenReturn(overFlowPayment);
        Assert.assertThrows("该挂账流水正在被处理中，请稍后重试", AbstractMethodError.class,()->chargeUpService.handleByScene(editChargeUpRecordReqBO, overFlowPayment));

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