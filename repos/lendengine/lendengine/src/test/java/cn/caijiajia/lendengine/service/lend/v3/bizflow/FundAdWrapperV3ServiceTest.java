package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.common.bo.FundInfoV3;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Method;
import java.util.*;

import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.FACTS_ASSET_ID_LIST;
import static cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

public class FundAdWrapperV3ServiceTest {

    @InjectMocks
    private FundAdWrapperV3Service fundAdWrapperV3Service;

    @Mock
    private ProcessContext<LendRouteContextV3> mockProcessContext;

    @Mock
    private LendRouteContextV3 mockContext;

    @Mock
    private Configs configs;

    public static final String FACTS_ADMISSION_RESULT = "leAdmissionResultList";
    public static final String FACTS_RISK_DEAD_KEY = "originalObject";
    public static final String FACTS_ASSET_ID = "assetId";
    public static final String FACTS_ADMISSION_LIST = "leAdmissionList";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        // 初始化 mock 对象的基本行为
        when(mockProcessContext.getFacts()).thenReturn(new HashMap<>());
        when(mockContext.getFundInfoV3()).thenReturn(new FundInfoV3());
        when(mockContext.getLendRouteBoV3()).thenReturn(new LendRouteV3Bo());
        when(configs.getRouteDefaultAssetId()).thenReturn("ZYB-ZYB");
    }

    /**
     * 测试正常输入：admissionList 为合法 List<String>
     */
    @Test
    public void testValidateAndSetAdmissionList_NormalInput() throws Exception {
        // 准备数据
        List<String> admissionList = Collections.singletonList("FOCUS_LOAN-FOCUS_LOAN");
        Map<String, Object> assetIdList = new HashMap<>();
        assetIdList.put(FACTS_ASSET_ID_LIST, admissionList);
        Map<String,Object> map = new HashMap<>();
        map.put(FACTS_RISK_DEAD_KEY,assetIdList);
        map.put(LendRouteV3Constants.YI_DUN_DECISION_RESULT,YI_DUN_DECISION_STATUS_ACCEPT);
        List<Map<String,Object>> resultList = Collections.singletonList(map);
        when(mockProcessContext.getFacts()).thenReturn(Collections.singletonMap("leAdmissionResultList", (Object) resultList));

        // 调用私有方法
        invokeValidateAndSetAdmissionList(mockProcessContext, mockContext);

        // 验证结果
        assertEquals(admissionList, mockContext.getFundInfoV3().getProcessAfterAdmission());
    }

    /**
     * 测试空输入：admissionList 不存在，走兜底逻辑（lendRuleMap）
     */
    @Test
    public void testValidateAndSetAdmissionList_EmptyInput_UseFallback() throws Exception {
        // 准备数据
        List<String> admissionList = Arrays.asList("ZYB-ZYB");

        // 不设置 admissionList
        // 调用私有方法
        invokeValidateAndSetAdmissionList(mockProcessContext, mockContext);

        // 验证是否从 lendRuleMap 中提取了 keySet
        assertEquals(admissionList, mockContext.getFundInfoV3().getProcessAfterAdmission());
    }

    /**
     * 测试错误类型输入：admissionList 是 String 类型，进入兜底逻辑
     */
    @Test
    public void testValidateAndSetAdmissionList_InvalidType_FallbackUsed() throws Exception {
        // 设置错误类型的值
        when(mockProcessContext.getFacts()).thenReturn(Collections.singletonMap("leAdmissionResultList", (Object) "invalid-string"));

        // 准备数据
        List<String> admissionList = Arrays.asList("ZYB-ZYB");

        // 调用私有方法
        invokeValidateAndSetAdmissionList(mockProcessContext, mockContext);

        // 验证是否使用了兜底逻辑
        assertEquals(admissionList, mockContext.getFundInfoV3().getProcessAfterAdmission());
    }


    /**
     * 使用反射调用 validateAndSetAdmissionList 私有方法
     */
    private void invokeValidateAndSetAdmissionList(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) throws Exception {
        Method method = FundAdWrapperV3Service.class.getDeclaredMethod("validateAndSetAdmissionList", ProcessContext.class, LendRouteContextV3.class);
        method.setAccessible(true);
        method.invoke(fundAdWrapperV3Service, processContext, context);
    }
}
