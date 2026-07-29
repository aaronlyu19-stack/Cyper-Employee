package cn.caijiajia.accountingoperation.offline.reserve;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductConfigBo;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.CommonGrayEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresSubmitReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoUpdateReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.service.accountadjust.customer.CustomerAccountAdjustService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveQueryService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * Author:  Xia Yu
 * Description:  线下还款
 * Date:Create:  in 2024/4/15 18:42
 */
@Slf4j
public class OfflinelineTest  extends BaseTestMock {

    private UserApplyInfoResp userInfo;
    private OverFlowPayment overFlowPayment;
    @Spy
    private ManualDeductCommonService manualDeductCommonService;

    @Mock
    private Configs configs;
    public static final String PATH = "manualDeduct";

    @Spy
    private OfflineRepayReserveService offlineRepayReserveService;

    @Mock
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Mock
    private OfflineRepayReserveProcessMapper repayReserveProcessMapper;
    @Mock
    private OfflineReserveQueryService offlineReserveQueryService;


    @InjectMocks
    private ChargeUpService chargeUpService;


    private ReserveInfoUpdateReq req;
    private String invokeFlag = "testInvokeFlag";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        configs = Mockito.mock(Configs.class);
        ReflectUtil.setFieldValue(offlineRepayReserveService, "offlineReserveRepayClientProxy", offlineReserveRepayClientProxy);
        userInfo = new UserApplyInfoResp();
        userInfo.setUid("123");

        overFlowPayment = new OverFlowPayment();
        overFlowPayment.setAbstr("还款人: 张三");
        overFlowPayment.setPaymentName("张三的还款");
        overFlowPayment.setRepayUid("123");
    }




    @Test
    public void testUpdateReserveInfoWithCheckCreatorAndValidStatus() {
        req = new ReserveInfoUpdateReq();
        req.setReserveNo("testReserveNo");
        req.setSetAsInvalid(true);
        req.setCheckCreator(false);
        // Setup
        when(offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(any(OfflineReserveRepayQueryReq.class))).thenReturn(createMockReserveInfo());
        when(offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(any(OfflineReserveRepayReq.class), eq(invokeFlag)))
                .thenReturn(createMockRepayResp());
        // Execution
        offlineRepayReserveService.updateReserveInfo(req, invokeFlag);

        // Verification
        verify(offlineReserveRepayClientProxy, times(1)).saveOfflineRepayReserveInfo(any(OfflineReserveRepayReq.class), eq(invokeFlag));
        verify(repayReserveProcessMapper, times(1)).updateByPrimaryKeySelective(any(OfflineRepayReserveProcess.class));
    }

    @Test
    public void testUpdateReserveInfoWithCheckCreatorAndValidStatus2() {
        req = new ReserveInfoUpdateReq();
        req.setReserveNo("testReserveNo");
        req.setSetAsInvalid(true);
        String uid = ParameterThreadLocal.getUid();
        ParameterThreadLocal.setUid("creatorId_dc16e83a6b88");
        // Setup
        when(offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(any(OfflineReserveRepayQueryReq.class))).thenReturn(createMockReserveInfo());
        when(offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(any(OfflineReserveRepayReq.class), eq(invokeFlag)))
                .thenReturn(createMockRepayResp());
        // Execution
        offlineRepayReserveService.updateReserveInfo(req, invokeFlag);

        // Verification
        verify(offlineReserveRepayClientProxy, times(1)).saveOfflineRepayReserveInfo(any(OfflineReserveRepayReq.class), eq(invokeFlag));
        verify(repayReserveProcessMapper, times(1)).updateByPrimaryKeySelective(any(OfflineRepayReserveProcess.class));
    }

    private OfflineReserveRepayQueryResp createMockReserveInfo() {
        OfflineReserveRepayQueryResp reserveRepayDetail = JSON.parseObject("{\"details\":[{\"reserveNo\":\"reserveNo_feb62c1febe3\",\"offlineRepayReserveInfoItem\":{\"uid\":\"uid_a69781cec271\",\"name\":\"name_64289d497559\",\"mobile\":\"mobile_05eb52d99698\",\"reserveNo\":\"reserveNo_1e4622ace772\",\"reserveChannel\":\"OP\",\"reserveDate\":\"2024-08-07 12:56:36\",\"reserveStatus\":\"INIT\",\"amount\":0,\"repayAmount\":0,\"isAccountAdjust\":\"isAccountAdjust_9cbf2d17466a\",\"accountAdjustType\":\"accountAdjustType_a3c94f773b2f\",\"accountAdjustAmount\":0,\"accountAdjustReason\":\"accountAdjustReason_c65c7eb1e741\",\"adjustGroup\":\"adjustGroup_399f2311b5c1\",\"remark\":\"remark_4a073016e64f\",\"extend\":\"extend_7b755a17da15\",\"creatorId\":\"creatorId_dc16e83a6b88\",\"operator\":\"operator_cec422c1e3ac\",\"errorCode\":\"errorCode_01d90e7607e4\",\"errorMsg\":\"errorMsg_3eab0fa64126\",\"parRepaymentFlag\":\"parRepaymentFlag_b5e8e288573d\",\"superiorReserveNo\":\"superiorReserveNo_0878916863d4\",\"submitAmount\":0,\"tradeType\":\"tradeType_fece98e1feff\"},\"offlineRepayReserveDetailItems\":[{\"reserveNo\":\"reserveNo_63e4600bf82c\",\"orderNo\":\"orderNo_1413bc13aeea\",\"stagePlanNo\":\"stagePlanNo_733f7082661a\",\"stageNo\":0,\"amount\":0,\"repayAmount\":0,\"repayDate\":\"2024-08-07 12:56:36\",\"extend\":\"extend_9f1e1d0574c2\",\"stmtNo\":\"stmtNo_bcbdb07330ef\"}]}],\"respCode\":\"respCode_7362c8555d5e\",\"respDesc\":\"respDesc_f59d6f6f1cf7\"}", OfflineReserveRepayQueryResp.class);
        return reserveRepayDetail;
    }

    private OfflineReserveRepayQueryResp.ReserveRepayDetail createMockReserveInfoWithInvalidStatus() {
        OfflineReserveRepayQueryResp.ReserveRepayDetail reserveInfo = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        reserveInfo.setOfflineRepayReserveInfoItem(new OfflineRepayReserveInfoItem());
        reserveInfo.getOfflineRepayReserveInfoItem().setReserveStatus("INVALID");
        return reserveInfo;
    }

    private OfflineReserveRepayResp createMockRepayResp() {
        OfflineReserveRepayResp repayResp = new OfflineReserveRepayResp();
        repayResp.setRespCode("S_000");
        return repayResp;
    }


    @Test
    public void testIsSelfRepayNew_WhenPaymentNameInAbstr_ReturnsTrue() {
        UserApplyInfoResp userInfo = new UserApplyInfoResp();
        userInfo.setUid("123");
        userInfo.setName("张三");

        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setAbstr("还款人: 张三");
        overFlowPayment.setPaymentName("张三的还款");
        overFlowPayment.setRepayUid("123");
        // 当摘要中包含paymentName时，返回true
        overFlowPayment.setAbstr("这是张三的还款");
        assertTrue(chargeUpService.isSelfRepayNew(userInfo, overFlowPayment));
    }

    @Test
    public void testIsSelfRepayNew_WhenRepayUidEqualsUid_ReturnsTrue() {
        // 当repayUid和uid相等时，返回true
        overFlowPayment.setRepayUid("123");
        assertTrue(chargeUpService.isSelfRepayNew(userInfo, overFlowPayment));
    }

    @Test
    public void testIsSelfRepayNew_WhenNotSelfRepay_ReturnsFalse() {
        // 当条件不满足时，返回false
        overFlowPayment.setRepayUid("456");
        assertFalse(chargeUpService.isSelfRepayNew(userInfo, overFlowPayment));
    }

    @Test
    public void testIsSelfRepayNew_WithNullUserInfo_ReturnsFalse() {
        // 当userInfo为空时，返回false
        userInfo = null;
        assertFalse(chargeUpService.isSelfRepayNew(userInfo, overFlowPayment));
    }

}
