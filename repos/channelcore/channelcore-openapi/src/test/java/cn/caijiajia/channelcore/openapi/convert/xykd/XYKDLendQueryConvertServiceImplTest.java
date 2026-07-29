package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.entity.xykd.Response;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.math.BigDecimal;

import static org.junit.Assert.*;

/**
 * XYKDLendQueryConvertServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-11-10
 */
public class XYKDLendQueryConvertServiceImplTest {

    @Spy
    @InjectMocks
    private XYKDLendQueryConvertServiceImpl convertService;

    @Mock
    private ConfigsUtil configsUtil;

    private Request mockRequest;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试 responseBody 不是 LendQueryResponse 实例时,直接返回原响应
     */
    @Test
    public void testConvertToDto_NotLendQueryResponse() {
        // 准备测试数据
        DefaultResponseBody responseBody = new DefaultResponseBody();
        Response resp = createMockResponse();

        // 执行转换
        Object result = convertService.convertToDto(responseBody, resp, mockRequest);

        // 验证结果
        assertSame("当responseBody不是LendQueryResponse实例时,应直接返回原响应", resp, result);

        // 验证yearRate未被修改
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("yearRate应保持原值", new BigDecimal("0.1599"), yearRate);
    }

    /**
     * 测试 whetherAmc 为 Y 时,修改 yearRate 为 0.2399
     */
    @Test
    public void testConvertToDto_WhetherAmcIsY() {
        // 准备测试数据
        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setWhetherAmc(Indicator.Y.name());

        Response resp = createMockResponse();

        // Mock 开关为开启状态（默认行为）
        Mockito.when(configsUtil.getChannelCoreSwitch(SystemConstant.XYKD_ROUTENAME, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE))
                .thenReturn(true);

        // 执行转换
        Object result = convertService.convertToDto(lendQueryResponse, resp, mockRequest);

        // 验证结果
        assertNotNull("转换结果不应为null", result);

        // 验证yearRate被修改为0.2399
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("当whetherAmc为Y时,yearRate应被修改为0.2399", new BigDecimal("0.2399"), yearRate);
    }

    /**
     * 测试 whetherAmc 为 N 时,不修改 yearRate
     */
    @Test
    public void testConvertToDto_WhetherAmcIsN() {
        // 准备测试数据
        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setWhetherAmc(Indicator.N.name());

        Response resp = createMockResponse();

        // 执行转换
        Object result = convertService.convertToDto(lendQueryResponse, resp, mockRequest);

        // 验证结果
        assertNotNull("转换结果不应为null", result);

        // 验证yearRate保持原值
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("当whetherAmc为N时,yearRate应保持原值", new BigDecimal("0.1599"), yearRate);
    }

    /**
     * 测试 whetherAmc 为 null 时,不修改 yearRate
     */
    @Test
    public void testConvertToDto_WhetherAmcIsNull() {
        // 准备测试数据
        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setWhetherAmc(null);

        Response resp = createMockResponse();

        // 执行转换
        Object result = convertService.convertToDto(lendQueryResponse, resp, mockRequest);

        // 验证结果
        assertNotNull("转换结果不应为null", result);

        // 验证yearRate保持原值
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("当whetherAmc为null时,yearRate应保持原值", new BigDecimal("0.1599"), yearRate);
    }

    /**
     * 测试 whetherAmc 为其他字符串值时,不修改 yearRate
     */
    @Test
    public void testConvertToDto_WhetherAmcIsOtherValue() {
        // 准备测试数据
        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setWhetherAmc("UNKNOWN");

        Response resp = createMockResponse();

        // 执行转换
        Object result = convertService.convertToDto(lendQueryResponse, resp, mockRequest);

        // 验证结果
        assertNotNull("转换结果不应为null", result);

        // 验证yearRate保持原值
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("当whetherAmc为其他值时,yearRate应保持原值", new BigDecimal("0.1599"), yearRate);
    }

    /**
     * 测试固定利率开关关闭且whetherAmc为Y时，利率不变
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_Off_WithAmcY() {
        // 准备测试数据
        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setWhetherAmc(Indicator.Y.name());

        Response resp = createMockResponse();

        // Mock 开关为关闭状态
        Mockito.when(configsUtil.getChannelCoreSwitch(SystemConstant.XYKD_ROUTENAME, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE))
                .thenReturn(false);

        // 执行转换
        Object result = convertService.convertToDto(lendQueryResponse, resp, mockRequest);

        // 验证结果
        assertNotNull("转换结果不应为null", result);

        // 验证利率保持原值，未被修改为固定值
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("当开关关闭时,即使whetherAmc为Y,yearRate也应保持原值", new BigDecimal("0.1599"), yearRate);
    }

    /**
     * 测试固定利率开关开启且whetherAmc为Y时，利率被修改为0.2399
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_On_WithAmcY() {
        // 准备测试数据
        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setWhetherAmc(Indicator.Y.name());

        Response resp = createMockResponse();

        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(SystemConstant.XYKD_ROUTENAME, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE))
                .thenReturn(true);

        // 执行转换
        Object result = convertService.convertToDto(lendQueryResponse, resp, mockRequest);

        // 验证结果
        assertNotNull("转换结果不应为null", result);

        // 验证利率被修改为固定值0.2399
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("当开关开启且whetherAmc为Y时,yearRate应被修改为0.2399", new BigDecimal("0.2399"), yearRate);

        // 验证开关被调用
        Mockito.verify(configsUtil).getChannelCoreSwitch(SystemConstant.XYKD_ROUTENAME, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE);
    }

    /**
     * 测试固定利率开关开启但whetherAmc为N时，利率不变
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_On_WithAmcN() {
        // 准备测试数据
        LendQueryResponse lendQueryResponse = new LendQueryResponse();
        lendQueryResponse.setWhetherAmc(Indicator.N.name());

        Response resp = createMockResponse();

        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(SystemConstant.XYKD_ROUTENAME, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE))
                .thenReturn(true);

        // 执行转换
        Object result = convertService.convertToDto(lendQueryResponse, resp, mockRequest);

        // 验证结果
        assertNotNull("转换结果不应为null", result);

        // 验证利率保持原值，因为whetherAmc不是Y
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("当开关开启但whetherAmc为N时,yearRate应保持原值", new BigDecimal("0.1599"), yearRate);
    }

    /**
     * 测试固定利率开关开启、whetherAmc为Y但responseBody不是LendQueryResponse时，利率不变
     */
    @Test
    public void testConvertToDto_FixedInterestRateSwitch_On_NotLendQueryResponse() {
        // 准备测试数据
        DefaultResponseBody responseBody = new DefaultResponseBody();
        Response resp = createMockResponse();

        // Mock 开关为开启状态
        Mockito.when(configsUtil.getChannelCoreSwitch(SystemConstant.XYKD_ROUTENAME, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE))
                .thenReturn(true);

        // 执行转换
        Object result = convertService.convertToDto(responseBody, resp, mockRequest);

        // 验证结果
        assertNotNull("转换结果不应为null", result);

        // 验证利率保持原值，因为responseBody���是LendQueryResponse实例
        BigDecimal yearRate = (BigDecimal) JSONPath.read(JSON.toJSONString(result), "$.content.data.yearRate");
        assertEquals("当responseBody不是LendQueryResponse实例时,yearRate应保持原值", new BigDecimal("0.1599"), yearRate);
    }

    /**
     * 创建模拟的响应对象,包含完整的 content.data.yearRate 路径
     */
    private Response createMockResponse() {
        Response response = new Response();

        Response.Content content = new Response.Content();
        JSONObject data = new JSONObject();
        data.put("yearRate", new BigDecimal("0.1599"));
        data.put("amount", 100000);
        data.put("loanStatus", "SUCCESS");

        content.setData(data);
        response.setContent(content);

        return response;
    }
}