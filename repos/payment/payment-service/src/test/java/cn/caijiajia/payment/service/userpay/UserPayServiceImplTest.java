package cn.caijiajia.payment.service.userpay;

import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.constant.ReconDiffHandlePlanEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayChannelRouterContext;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoInput;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoOutput;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCallBackReponse;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCallBackRequest;
import cn.caijiajia.payment.service.base.BaseMockTest;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.factory.ReconDiffHandleFactory;
import cn.caijiajia.payment.service.common.recon.impl.UserPayDataRepairReconDiffDealServiceImpl;
import cn.caijiajia.payment.service.common.recon.impl.UserPayRefundReconDiffDealServiceImpl;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.service.userpay.impl.UserPayServiceImpl;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class UserPayServiceImplTest extends BaseMockTest {

    @InjectMocks
    private UserPayServiceImpl userPayServiceImpl;

    @Mock
    private BizSystemTriggerService bizSystemTriggerService;

    @Mock
    protected ISignContractService signContractService;

    @Mock
    private ITransService transService;

    @Mock
    private PaymentConfigs paymentConfigs;

    @Mock
    private ReconDiffHandleFactory reconDiffHandleFactory;

    @Mock
    private UserPayDataRepairReconDiffDealServiceImpl userPayDataRepairReconDiffDealService;
    @Mock
    private UserPayRefundReconDiffDealServiceImpl userPayRefundReconDiffDealService;

    @Test
    public void testGetUserPayToolInfoBizFlowReturnNull() {
        GetUserPayToolInfoInput getUserPayToolInfoInput = buildGetUserPayToolInfoInput();

        Mockito.when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(SystemPlanExecBo.class), Mockito.any())).thenReturn(null);

        try {
            userPayServiceImpl.getUserPayToolInfo(getUserPayToolInfoInput);
        } catch (CjjClientException cjjClientException) {
            Assert.assertTrue(ErrorResponseConstants.USER_PAY_CHANNEL_ROUTER_BIZFLOW_ERROR_CODE == cjjClientException.getCode());
        }
    }

    @Test
    public void testGetUserPayToolInfoNoSuccessSignContract() {
        GetUserPayToolInfoInput getUserPayToolInfoInput = buildGetUserPayToolInfoInput();
        BizSystemBo bizSystemBo = buildGetUserPayToolInfoBizSystemBo();

        Mockito.when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(SystemPlanExecBo.class), Mockito.any())).thenReturn(bizSystemBo);
        Mockito.when(signContractService.list(Mockito.any(QuerySignContractInfoInput.class))).thenReturn(null);

        GetUserPayToolInfoOutput userPayToolInfo = userPayServiceImpl.getUserPayToolInfo(getUserPayToolInfoInput);

        Assert.assertTrue(CollectionUtils.isEmpty(userPayToolInfo.getPayChannelInfoList()));
    }

    @Test
    public void testGetUserPayToolInfoBizFlowChannelIsNull() {
        GetUserPayToolInfoInput getUserPayToolInfoInput = buildGetUserPayToolInfoInput();
        BizSystemBo bizSystemBo = buildGetUserPayToolInfoBizSystemBo();
        UserPayChannelRouterContext userPayChannelRouterContext = JSONObject.parseObject(JSONObject.toJSONString(bizSystemBo.getBizflowResp().getRequestParam()), UserPayChannelRouterContext.class);
        userPayChannelRouterContext.setPayRouterResultFullParam(null);
        bizSystemBo.getBizflowResp().setRequestParam(userPayChannelRouterContext);

        Mockito.when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(SystemPlanExecBo.class), Mockito.any())).thenReturn(bizSystemBo);


        GetUserPayToolInfoOutput userPayToolInfo = userPayServiceImpl.getUserPayToolInfo(getUserPayToolInfoInput);

        Assert.assertTrue(CollectionUtils.isEmpty(userPayToolInfo.getPayChannelInfoList()));
    }

    @Test
    public void testGetUserPayToolInfo() {
        GetUserPayToolInfoInput getUserPayToolInfoInput = buildGetUserPayToolInfoInput();
        BizSystemBo bizSystemBo = buildGetUserPayToolInfoBizSystemBo();
        List<SignContractInfoOutput> signContractInfoOutputList = buildGetUserPayToolInfoSignContractSuccess();

        Mockito.when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(SystemPlanExecBo.class), Mockito.any())).thenReturn(bizSystemBo);
        Mockito.when(signContractService.list(Mockito.any(QuerySignContractInfoInput.class))).thenReturn(signContractInfoOutputList);

        GetUserPayToolInfoOutput userPayToolInfo = userPayServiceImpl.getUserPayToolInfo(getUserPayToolInfoInput);

        Assert.assertTrue(!CollectionUtils.isEmpty(userPayToolInfo.getPayChannelInfoList()));
    }

    @Test
    public void testResultCallBack() {
        UserPayCallBackRequest userPayCallBackRequest = buildUserPayCallBackRequest();

        // mock
        Mockito.when(transService.getMerchSerialChannelTransType(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildUserPayCallBackFailedTransLog());
        Mockito.when(paymentConfigs.getUserPayConfigV2()).thenReturn(buildUserPayConfigV2());
        Mockito.when(reconDiffHandleFactory.getReconDiffDealService(Mockito.any(ReconDiffHandlePlanEnum.class))).thenReturn(userPayDataRepairReconDiffDealService);

        // invoke
        UserPayCallBackReponse userPayCallBackReponse = userPayServiceImpl.resultCallBack(userPayCallBackRequest);

        Assert.assertNotNull(userPayCallBackReponse);
    }

    @Test
    public void testTransLogExtendAddShareInfo_EmptyShareInfoList() {
        // Given
        AbstractUserPayService service = new AbstractUserPayService() {};
        TransLogInfo transLogInfoDb = new TransLogInfo();
        TransLogInfo updateTransLogInfo = new TransLogInfo();
        List<MulShareInfo> emptyList = new ArrayList<>();

        // When
        service.transLogExtendAddShareInfo(transLogInfoDb, updateTransLogInfo, emptyList);

        // Then
        assertNull(updateTransLogInfo.getExtend());
    }

    @Test
    public void testTransLogExtendAddShareInfo_WithExistingExtend() {
        // Given
        AbstractUserPayService service = new AbstractUserPayService() {};
        TransLogInfo transLogInfoDb = new TransLogInfo();
        transLogInfoDb.setExtend(new JSONObject());

        TransLogInfo updateTransLogInfo = new TransLogInfo();
        List<MulShareInfo> shareInfoList = new ArrayList<>();
        shareInfoList.add(new MulShareInfo());

        // When
        service.transLogExtendAddShareInfo(transLogInfoDb, updateTransLogInfo, shareInfoList);

        // Then
        assertNotNull(updateTransLogInfo.getExtend());
        assertEquals(shareInfoList,
                updateTransLogInfo.getExtend().get(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_MUL_SHARE_INFO_LIST));
    }

    @Test
    public void testTransLogExtendAddShareInfo_WithoutExistingExtend() {
        // Given
        AbstractUserPayService service = new AbstractUserPayService() {};
        TransLogInfo transLogInfoDb = new TransLogInfo();
        JSONObject transLogExtendJson = new JSONObject();
        transLogExtendJson.put(TransLogInfo.EXTEND_KEY_OPERATE_TYPE, "TEST");
        transLogInfoDb.setExtend(transLogExtendJson);

        TransLogInfo updateTransLogInfo = new TransLogInfo();
        List<MulShareInfo> shareInfoList = new ArrayList<>();
        shareInfoList.add(new MulShareInfo());

        // When
        service.transLogExtendAddShareInfo(transLogInfoDb, updateTransLogInfo, shareInfoList);

        // Then
        assertNotNull(updateTransLogInfo.getExtend());
        assertEquals(shareInfoList,
                updateTransLogInfo.getExtend().get(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_MUL_SHARE_INFO_LIST));
        assertEquals("TEST",
                updateTransLogInfo.getExtend().get(TransLogInfo.EXTEND_KEY_OPERATE_TYPE));
    }

    private UserPayConfigV2 buildUserPayConfigV2() {
        String jsonString = toJsonString("mockData/userpay/UserPayConfigV2.json");
        return JSONObject.parseObject(jsonString, UserPayConfigV2.class);
    }

    private UserPayCallBackRequest buildUserPayCallBackRequest() {
        String jsonString = toJsonString("mockData/userpay/UserPayCallBackRequest.json");
        return JSONObject.parseObject(jsonString, UserPayCallBackRequest.class);
    }

    private TransLogInfo buildUserPayCallBackFailedTransLog() {
        String jsonString = toJsonString("mockData/userpay/UserPayCallBackFailedTransLogInfo.json");
        return JSONObject.parseObject(jsonString, TransLogInfo.class);
    }

    private BizSystemBo buildGetUserPayToolInfoBizSystemBo() {
        String jsonString = toJsonString("mockData/userpay/GetUserPayToolInfoBizSystemBo.json");
        return JSONObject.parseObject(jsonString, BizSystemBo.class);
    }

    private List<SignContractInfoOutput> buildGetUserPayToolInfoSignContractSuccess() {
        String jsonString = toJsonString("mockData/userpay/GetUserPayToolInfoSignContractSuccess.json");
        return JSONObject.parseArray(jsonString, SignContractInfoOutput.class);
    }

    private GetUserPayToolInfoInput buildGetUserPayToolInfoInput() {
        String jsonString = toJsonString("mockData/userpay/GetUserPayToolInfoInput.json");
        return JSONObject.parseObject(jsonString, GetUserPayToolInfoInput.class);
    }


}
