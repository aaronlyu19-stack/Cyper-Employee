package cn.caijiajia.channelcore.test.conver.settlecert;

import cn.caijiajia.channelcore.constants.enums.SettleCertStatusEnum;
import cn.caijiajia.channelcore.difference.jingdong.conver.settlecert.JingdongSettleCertQueryConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.service.config.Configs;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * 京东结清证明查询转换器单元测试
 *
 * @author liuchenglong
 * @date 2025-09-03 15:30
 */
@RunWith(PowerMockRunner.class)
public class JingdongSettleCertQueryConvertorTest {

    @InjectMocks
    private JingdongSettleCertQueryConvertor convertor;

    @Mock
    private Configs configs;

    @Before
    public void setUp() {
        when(configs.getChannelParams()).thenReturn(new HashMap<>(16));
    }

    /**
     * 测试convertorToRequest方法 - 正常情况，包含applyNo
     */
    @Test
    public void testConvertorToRequestWithApplyNo() {
        // 准备测试数据
        String jsonStr = "{\"applyNo\":\"123456\"}";

        // 执行测试
        Request result = convertor.convertorToRequest(jsonStr);

        // 验证结果
        assertNotNull(result);
        assertInstanceOf(SettleCertQueryRequest.class, result);
        SettleCertQueryRequest request = (SettleCertQueryRequest) result;
        assertEquals("123456", request.getApplySerial());
        assertNull(request.getChannelLoanId());
    }

    /**
     * 测试convertorToRequest方法 - 正常情况，包含cashId
     */
    @Test
    public void testConvertorToRequestWithCashId() {
        // 准备测试数据
        String jsonStr = "{\"cashId\":\"789012\"}";

        // 执行测试
        Request result = convertor.convertorToRequest(jsonStr);

        // 验证结果
        assertNotNull(result);
        assertInstanceOf(SettleCertQueryRequest.class, result);
        SettleCertQueryRequest request = (SettleCertQueryRequest) result;
        assertNull(request.getApplySerial());
        assertEquals("789012", request.getChannelLoanId());
    }

    /**
     * 测试convertorToRequest方法 - 异常情况，applyNo和cashId都为空
     */
    @Test
    public void testConvertorToRequestWithBothEmpty() {
        // 准备测试数据
        String jsonStr = "{}";

        // 验证异常
        BizException exception = assertThrows(BizException.class, () -> convertor.convertorToRequest(jsonStr));

        // 验证异常信息
        assertEquals(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), exception.getErrorCode());
        assertEquals("申请单号和提现单号不能同时为空", exception.getMessage());
    }

    /**
     * 测试convertToDto方法 - 正常情况，状态为ISSUED
     */
    @Test
    public void testConvertToDtoWithIssuedStatus() {
        // 准备测试数据
        SettleCertQueryResponse response = new SettleCertQueryResponse();
        response.setSettleCertStatus(SettleCertStatusEnum.ISSUED);

        // 执行测试
        Response result = convertor.convertToDto(response);

        // 验证结果
        assertNotNull(result);
        assertInstanceOf(JingdongBizInfo.class, result);
        JingdongBizInfo bizInfo = (JingdongBizInfo) result;
        assertEquals(RespJingdongSysCode.SUCCESS.getCode(), bizInfo.getBizCode());
        assertEquals(RespJingdongSysCode.SUCCESS.getMsg(), bizInfo.getBizMsg());
    }

    /**
     * 测试convertToDto方法 - 正常情况，状态为ISSUING
     */
    @Test
    public void testConvertToDtoWithIssuingStatus() {
        // 准备测试数据
        SettleCertQueryResponse response = new SettleCertQueryResponse();
        response.setSettleCertStatus(SettleCertStatusEnum.ISSUING);

        // 执行测试
        Response result = convertor.convertToDto(response);

        // 验证结果
        assertNotNull(result);
        assertInstanceOf(JingdongBizInfo.class, result);
        JingdongBizInfo bizInfo = (JingdongBizInfo) result;
        assertEquals(RespJingdongSysCode.INV50002.getCode(), bizInfo.getBizCode());
        assertEquals(RespJingdongSysCode.INV50002.getMsg(), bizInfo.getBizMsg());
    }

    /**
     * 测试convertToDto方法 - 异常情况，传入错误类型对象
     */
    @Test
    public void testConvertToDtoWithWrongType() {
        // 准备测试数据
        String wrongObject = "not a SettleCertQueryResponse";

        // 验证异常
        ServiceException exception = assertThrows(ServiceException.class, () -> convertor.convertToDto(wrongObject));

        // 验证异常信息
        assertEquals("返回的格式非法.", exception.getMessage());
    }
}
