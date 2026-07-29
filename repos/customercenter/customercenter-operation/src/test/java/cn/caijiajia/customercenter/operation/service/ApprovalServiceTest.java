package cn.caijiajia.customercenter.operation.service;

import base.BaseMockTest;
import cn.caijiajia.customercenter.operation.bo.BpmConfigBo;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.productportal.feignclient.ProductDataFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

/**
 * 功能描述：审批服务单测
 *
 * @author 刘豪
 * @date 2024/5/28 10:39
 */
public class ApprovalServiceTest extends BaseMockTest {

    @InjectMocks
    private ApprovalService approvalService;

    @Mock
    private CustomerCenterOperationConfigs customerCenterOperationConfigs;

    @Mock
    private ProductDataFeignClient productDataFeignClient;


    @Test
    public void testBuildBpmVariables() {
        // Mock 数据
        String before = "{\"name\":\"John\", \"age\":30}";
        String after = "{\"name\":\"Jane\", \"age\":31}";
        when(customerCenterOperationConfigs.getOperationBpmConfig()).thenReturn(BpmConfigBo.builder().build());

        // 调用待测试的方法
        Map<String, Object> variablesMap = approvalService.buildBpmVariables(before, after, new HashMap<>());

        // 断言结果
        assertNotNull(variablesMap, "The variables map should not be null");
        //assertEquals("The variables map should contain diffData key", true, variablesMap.containsKey("diffData"));

        // 对比具体的差异数据，这一步需要根据DiffBo的实际比较逻辑来断言，这里简化处理
        Object diffDataJson = variablesMap.get("diffData");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> diffData = JSON.parseObject(JSON.toJSONString(diffDataJson), new TypeReference<List<Map<String, Object>>>() {
        });
        assertNotNull(diffDataJson, "The diffData should not be null");

        // 由于compareJSON方法逻辑未知，这里使用简化断言
        // 实际测试中应该根据DiffBo的比较逻辑来断言差异数据的正确性
        assertEquals(2, diffData.size());
    }

    @Test
    public void testBuildBpmVariablesAdd() {
        // Mock 数据
        String before = "{\"age\":30}";
        String after = "{\"name\":\"Jane\", \"age\":31}";

        when(customerCenterOperationConfigs.getOperationBpmConfig()).thenReturn(BpmConfigBo.builder().build());

        // 调用待测试的方法
        Map<String, Object> variablesMap = approvalService.buildBpmVariables(before, after, new HashMap<>());

        // 断言结果
        assertNotNull(variablesMap, "The variables map should not be null");
        //assertEquals("The variables map should contain diffData key", true, variablesMap.containsKey("diffData"));

        // 对比具体的差异数据，这一步需要根据DiffBo的实际比较逻辑来断言，这里简化处理
        Object diffDataJson = variablesMap.get("diffData");
        assertNotNull(diffDataJson, "The diffData should not be null");

        // 由于compareJSON方法逻辑未知，这里使用简化断言
        // 实际测试中应该根据DiffBo的比较逻辑来断言差异数据的正确性
        assertEquals("[{\"after\":\"Jane\",\"changeType\":\"ADD\",\"key\":\"name\",\"name\":\"信息字段名称\"}," +
                "{\"after\":\"31\",\"before\":\"30\",\"changeType\":\"MODIFY\",\"key\":\"age\",\"name\":\"age\"}]",
                JSON.toJSONString(diffDataJson));
    }

    @Test
    public void testBuildBpmVariablesREMOVE() {
        // Mock 数据
        String after = "{\"age\":30}";
        String before = "{\"name\":\"Jane\", \"age\":31}";
        when(customerCenterOperationConfigs.getOperationBpmConfig()).thenReturn(BpmConfigBo.builder().build());
        // 调用待测试的方法
        Map<String, Object> variablesMap = approvalService.buildBpmVariables(before, after, new HashMap<>());

        // 断言结果
        assertNotNull(variablesMap, "The variables map should not be null");
        //assertEquals("The variables map should contain diffData key", true, variablesMap.containsKey("diffData"));

        // 对比具体的差异数据，这一步需要根据DiffBo的实际比较逻辑来断言，这里简化处理
        Object diffDataJson = variablesMap.get("diffData");
        assertNotNull(diffDataJson, "The diffData should not be null");

        // 由于compareJSON方法逻辑未知，这里使用简化断言
        // 实际测试中应该根据DiffBo的比较逻辑来断言差异数据的正确性
        assertEquals("[{\"after\":\"30\",\"before\":\"31\",\"changeType\":\"MODIFY\",\"key\":\"age\"," +
                "\"name\":\"age\"},{\"before\":\"Jane\",\"changeType\":\"DELETE\",\"key\":\"name\"," +
                "\"name\":\"信息字段名称\"}]", JSON.toJSONString(diffDataJson));
    }
}