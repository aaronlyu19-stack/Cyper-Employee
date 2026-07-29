package cn.caijiajia.accountingoperation.chargeUp;

import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpRecordReqBO;
import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineReceiptHandleResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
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
public class OfflineWorkerOrderChargeUpTest extends BaseTestMock {



    @Mock
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Mock
    private Configs configs;


    @Spy
    private FlowplusRpcService flowplusRpcService;
    public static final String PATH = "chargeUp";
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        configs = Mockito.mock(Configs.class);
    }


    /**
     * 一个流水是他人代还-他人代还
     */
    @Test
    public void userApplyInfoRespOptionalTest() {
        OfflineReceiptHandleResp req = loadTestObj(PATH, "offline_req.json", OfflineReceiptHandleResp.class);
        Boolean otherPay = flowplusRpcService.isOtherPay(req);
        Assert.assertTrue(otherPay);
    }


    /**
     * 2个流水是他人代还-他人代还
     */
    @Test
    public void userApplyInfoRespOptionalTest2() {
        OfflineReceiptHandleResp req = loadTestObj(PATH, "offline_req2.json", OfflineReceiptHandleResp.class);
        Boolean otherPay = flowplusRpcService.isOtherPay(req);
        Assert.assertTrue(otherPay);
    }

    /**
     * 1个流水是他人代还,一个不是-他人代还
     */
    @Test
    public void userApplyInfoRespOptionalTest3() {
        OfflineReceiptHandleResp req = loadTestObj(PATH, "offline_req3.json", OfflineReceiptHandleResp.class);
        Boolean otherPay = flowplusRpcService.isOtherPay(req);
        Assert.assertTrue(otherPay);
    }

    /**
     * 1个流水不是他人代还-false
     */
    @Test
    public void userApplyInfoRespOptionalTest4() {
        OfflineReceiptHandleResp req = loadTestObj(PATH, "offline_req4.json", OfflineReceiptHandleResp.class);
        Boolean otherPay = flowplusRpcService.isOtherPay(req);
        Assert.assertFalse(otherPay);
    }


    /**
     * 2个流水不是他人代还-false
     */
    @Test
    public void userApplyInfoRespOptionalTest5() {
        OfflineReceiptHandleResp req = loadTestObj(PATH, "offline_req5.json", OfflineReceiptHandleResp.class);
        Boolean otherPay = flowplusRpcService.isOtherPay(req);
        Assert.assertFalse(otherPay);
    }

}