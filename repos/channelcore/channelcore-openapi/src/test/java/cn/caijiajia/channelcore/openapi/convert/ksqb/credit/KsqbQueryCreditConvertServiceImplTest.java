package cn.caijiajia.channelcore.openapi.convert.ksqb.credit;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreditApplyState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRespCode;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQueryCreditResponse;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbResponse;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class KsqbQueryCreditConvertServiceImplTest {

    private static final String CHANNEL = "KSQB";
    private static final String LAW_ID = "testLawId";
    @InjectMocks
    private KsqbQueryCreditConvertServiceImpl convertService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    // ============================== scene 测试 ==============================
    @Test
    public void testScene() {
        assertEquals(RouteKey.QUERY_CREDIT, convertService.scene());
    }

    // ============================== channel 测试 ==============================
    @Test
    public void testChannel() {
        assertEquals(SystemConstant.KSQB_ROUTENAME, convertService.channel());
    }

    // ============================== convertToDto 测试 ==============================
    @Test
    public void testConvertToDto_SuccessStatus() {
        // 正常状态，不修改rate_list
        QueryCreditResponse responseBody = new QueryCreditResponse();
        responseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
        Object resp = new JSONObject().fluentPut("data", new JSONObject().fluentPut("rate_list", "test"));

        Object result = convertService.convertToDto(responseBody, resp, null);
        assertNotNull(JSONPath.read(resp.toString(), "$.data.rate_list"));
    }

    @Test
    public void testConvertToDto_FailureStatus() {
        // 异常状态，清除rate_list
        QueryCreditResponse responseBody = new QueryCreditResponse();
        responseBody.setResult(RespChannelCoreCode.STATUS_F.getCode());
        Object resp = new JSONObject().fluentPut("data", new JSONObject().fluentPut("rate_list", "test"));

        Object result = convertService.convertToDto(responseBody, resp, null);
        assertNull(JSONPath.read(resp.toString(), "$.data.rate_list"));
    }

    // ============================== exceptionConvert 测试 ==============================
    @Test
    public void testExceptionConvert_CreditSubmitHandleError() {
        // 处理中状态
        ServiceException ex = new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode(), "处理中");
        Request request = mock(Request.class);

        KsqbResponse result = (KsqbResponse) convertService.exceptionConvert(ex, request);
        KsqbQueryCreditResponse data = (KsqbQueryCreditResponse) result.getData();

        assertEquals(KsqbRespCode.SUCCESS.name(), data.getCode());
        assertEquals(KsqbCreditApplyState.PROCESSING.name(), data.getCreditApplyState());
    }

    @Test
    public void testExceptionConvert_CreditFailed() {
        // 失败状态
        ServiceException ex = new ServiceException(ChannelBusinessErrorEnum.CREDIT_FAILED.getCode(), "失败");
        Request request = mock(Request.class);

        KsqbResponse result = (KsqbResponse) convertService.exceptionConvert(ex, request);
        KsqbQueryCreditResponse data = (KsqbQueryCreditResponse) result.getData();

        assertEquals(KsqbRespCode.SUCCESS.name(), data.getCode());
        assertEquals(KsqbCreditApplyState.FAIL.name(), data.getCreditApplyState());
    }

    @Test
    public void testExceptionConvert_CreditNotExist() {
        // 记录不存在
        ServiceException ex = new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), "记录不存在");
        Request request = mock(Request.class);

        KsqbResponse result = (KsqbResponse) convertService.exceptionConvert(ex, request);
        KsqbQueryCreditResponse data = (KsqbQueryCreditResponse) result.getData();

        assertEquals(KsqbRespCode.RECORD_NOT_EXISTS.name(), data.getCode());
        assertNull(data.getInstitutionCreditApplyNo());
    }

    @Test
    public void testExceptionConvert_AccountNotExist() {
        // 账户不存在
        ServiceException ex = new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getCode(), "账户不存在");
        Request request = mock(Request.class);

        KsqbResponse result = (KsqbResponse) convertService.exceptionConvert(ex, request);
        KsqbQueryCreditResponse data = (KsqbQueryCreditResponse) result.getData();

        assertEquals(KsqbRespCode.RECORD_NOT_EXISTS.name(), data.getCode());
    }

    @Test
    public void testExceptionConvert_ParamError() {
        // 参数错误
        ServiceException ex = new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "参数错误");
        Request request = mock(Request.class);

        KsqbResponse result = (KsqbResponse) convertService.exceptionConvert(ex, request);
        KsqbQueryCreditResponse data = (KsqbQueryCreditResponse) result.getData();

        assertEquals(KsqbRespCode.INVALID_PARAM.name(), data.getCode());
    }

    @Test
    public void testExceptionConvert_OtherError() {
        // 其他异常返回null
        Throwable throwable = new RuntimeException("其他错误");
        Response result = convertService.exceptionConvert(throwable, null);
        assertNull(result);
    }
}