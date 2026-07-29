package cn.caijiajia.channelcore.test.conver.settlecert;

import cn.caijiajia.channelcore.difference.jingdong.conver.settlecert.JingdongSettleCertApplyConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert.JingdongSettleCertApplyRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert.JingdongSettleCertApplyResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertApplyResponse;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * 京东结清证证明申请转换器测试类
 *
 * @author liuchenglong
 * @date 2025-09-03 14:44
 */
@RunWith(PowerMockRunner.class)
public class JingdongSettleCertApplyConvertorTest {
    private JingdongSettleCertApplyConvertor convertor;

    @Before
    public void setUp() {
        convertor = new JingdongSettleCertApplyConvertor();
    }

    /**
     * 测试convertorToRequest方法 - 正常情况
     */
    @Test
    public void testConvertorToRequest_Normal() {
        // 准备测试数据
        String jsonString = "{\"applyDate\":\"2023-01-01\",\"applyNo\":\"APP123\",\"cashId\":\"CASH456\"}";
        JingdongSettleCertApplyRequest mockRequest = new JingdongSettleCertApplyRequest();
        mockRequest.setApplyDate("2023-01-01");
        mockRequest.setApplyNo("APP123");
        mockRequest.setCashId("CASH456");

        // 执行测试
        Request result = convertor.convertorToRequest(jsonString);

        // 验证结果
        assertNotNull(result);
        assertTrue(result instanceof SettleCertApplyRequest);
        SettleCertApplyRequest settleCertApplyRequest = (SettleCertApplyRequest) result;
        assertEquals("APP123", settleCertApplyRequest.getApplySerial());
        assertEquals("CASH456", settleCertApplyRequest.getChannelLoanId());
        assertNotNull(settleCertApplyRequest.getExtendInfo());
        assertEquals("2023-01-01", settleCertApplyRequest.getExtendInfo().getApplyDate());
    }

    /**
     * 测试convertorToRequest方法 - 参数验证失败
     */
    @Test(expected = Exception.class)
    public void testConvertorToRequest_ValidateFail() {
        // 准备测试数据
        String jsonString = "{\"applyDate\":null,\"applyNo\":\"APP123\",\"cashId\":\"CASH456\"}";
        // 执行测试，期望抛出异常
        convertor.convertorToRequest(jsonString);
    }

    /**
     * 测试convertToDto方法 - 正常情况
     */
    @Test
    public void testConvertToDto_Normal() {
        // 准备测试数据
        SettleCertApplyResponse mockResponse = new SettleCertApplyResponse();

        // 执行测试
        Response result = convertor.convertToDto(mockResponse);

        // 验证结果
        assertNotNull(result);
        assertTrue(result instanceof JingdongSettleCertApplyResponse);
        JingdongSettleCertApplyResponse jingdongResponse = (JingdongSettleCertApplyResponse) result;
        assertEquals(RespJingdongSysCode.SUCCESS.getCode(), jingdongResponse.getBizCode());
        assertEquals(RespJingdongSysCode.SUCCESS.getMsg(), jingdongResponse.getBizMsg());
        assertEquals(JingdongSettleCertApplyResponse.APPLY_SUCCESS, jingdongResponse.getResult());
    }

    /**
     * 测试convertToDto方法 - 非法响应对象
     */
    @Test(expected = ServiceException.class)
    public void testConvertToDto_IllegalResponse() {
        // 准备测试数据
        String illegalResponse = "非法响应对象";

        // 执行测试，期望抛出ServiceException
        convertor.convertToDto(illegalResponse);
    }

    /**
     * 测试exceptionConvert方法 - 处理SETTLE_CERT_APPLY_ERROR异常
     */
    @Test
    public void testExceptionConvert_SettleCertApplyError() {
        // 准备测试数据
        ApiBizException exception = new ApiBizException(ResponseEnum.SETTLE_CERT_APPLY_ERROR.getCode(), "结清证明申请失败");

        // 执行测试
        Response result = convertor.exceptionConvert(exception);

        // 验证结果
        assertNotNull(result);
        assertInstanceOf(JingdongSettleCertApplyResponse.class, result);
        JingdongSettleCertApplyResponse jingdongResponse = (JingdongSettleCertApplyResponse) result;
        assertEquals(RespJingdongSysCode.SUCCESS.getCode(), jingdongResponse.getBizCode());
        assertEquals(RespJingdongSysCode.SUCCESS.getMsg(), jingdongResponse.getBizMsg());
        assertEquals(JingdongSettleCertApplyResponse.APPLY_FAIL, jingdongResponse.getResult());
        assertEquals("结清证明申请失败", jingdongResponse.getReason());
    }

    /**
     * 测试exceptionConvert方法 - 处理其他ApiBizException异常
     */
    @Test
    public void testExceptionConvert_OtherApiBizException() {
        // 准备测试数据
        ApiBizException exception = new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), "系统异常");
        // 执行测试
        Response result = convertor.exceptionConvert(exception);
        assertNotNull(result);
        assertTrue(result instanceof JingdongResponseBody);
    }

    /**
     * 测试exceptionConvert方法 - 处理非ApiBizException异常
     */
    @Test
    public void testExceptionConvert_NonApiBizException() {
        // 准备测试数据
        RuntimeException exception = new RuntimeException("运行时异常");
        // 执行测试
        Response result = convertor.exceptionConvert(exception);
        assertNotNull(result);
        assertTrue(result instanceof JingdongResponseBody);
    }
}
