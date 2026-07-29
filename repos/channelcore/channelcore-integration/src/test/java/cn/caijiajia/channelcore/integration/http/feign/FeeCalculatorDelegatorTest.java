package cn.caijiajia.channelcore.integration.http.feign;

import cn.caijiajia.channelcore.integration.http.feign.feecalculator.FeeCalculatorDelegator;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductSubMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FeeCalculatorDelegatorTest {

    private static final String SERIAL = "202505220004";
    private static final String CHANNEL = "testChannel";
    private static final String UID = "testUserId";
    private static final Integer PRINCIPAL = 100000; // 1000元（单位：分）
    private static final Integer TOTAL_STAGE = 3;
    private static final BigDecimal ANNUAL_FEE_RATE = new BigDecimal("0.12"); // 12%
    private static final String PRODUCT_CD = "PRODUCT_001";
    @Mock
    private LoanTrialFeignClient loanTrialFeignClient;
    @Mock
    private ProductMappingService productMappingService;
    @InjectMocks
    private FeeCalculatorDelegator delegator;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    // ============================== getLoanTrial 测试 ==============================
    @Test
    public void testGetLoanTrial_WithValidUid() {
        // 准备参数：uid不为空
        LoanTrialResp mockResp = new LoanTrialResp();
        when(loanTrialFeignClient.getLoanTrial(any(LoanTrialReq.class))).thenReturn(mockResp);

        // 模拟产品映射
        ProductGroupMapping productGroup = createProductGroupMapping();
        when(productMappingService.mapProductGroup(BusinessTypeEnum.API_ASSET)).thenReturn(productGroup);

        // 执行测试
        LoanTrialResp response = delegator.getLoanTrial(SERIAL, CHANNEL, UID, PRINCIPAL, TOTAL_STAGE, ANNUAL_FEE_RATE, PRODUCT_CD);

        // 验证响应
        assertSame(mockResp, response);
    }

    @Test
    public void testGetLoanTrial_WithoutUid() {
        // 准备参数：uid为空，使用UUID生成
        LoanTrialResp mockResp = new LoanTrialResp();
        when(loanTrialFeignClient.getLoanTrial(any(LoanTrialReq.class))).thenReturn(mockResp);

        // 模拟产品映射
        ProductGroupMapping productGroup = createProductGroupMapping();
        when(productMappingService.mapProductGroup(BusinessTypeEnum.API_ASSET)).thenReturn(productGroup);

        // 执行测试（uid为null）
        LoanTrialResp response = delegator.getLoanTrial(SERIAL, CHANNEL, null, PRINCIPAL, TOTAL_STAGE, ANNUAL_FEE_RATE, PRODUCT_CD);

        assertNotNull(response);

    }

    @Test
    public void testGetLoanTrial_ProductMappingNull() {
        // 模拟产品映射为空
        when(productMappingService.mapProductGroup(BusinessTypeEnum.API_ASSET)).thenReturn(null);

        // 执行测试
        LoanTrialResp response = delegator.getLoanTrial(SERIAL, CHANNEL, UID, PRINCIPAL, TOTAL_STAGE, ANNUAL_FEE_RATE, PRODUCT_CD);

        assertNull(response);
    }

    @Test
    public void testGetLoanTrial_SubMappingNotFound() {
        // 模拟产品子映射不存在
        ProductGroupMapping productGroup = createProductGroupMapping();
        productGroup.getProductMappings().get(0).setSubMappings(Collections.emptyList()); // 清空子映射
        when(productMappingService.mapProductGroup(BusinessTypeEnum.API_ASSET)).thenReturn(productGroup);

        // 执行测试
        LoanTrialResp response = delegator.getLoanTrial(SERIAL, CHANNEL, UID, PRINCIPAL, TOTAL_STAGE, ANNUAL_FEE_RATE, PRODUCT_CD);

        assertNull(response);
    }

    // ============================== 辅助方法 ==============================
    private ProductGroupMapping createProductGroupMapping() {
        ProductGroupMapping group = new ProductGroupMapping();
        group.setProductGroup("PRODUCT_GROUP_001");

        ProductMapping productMapping = new ProductMapping();
        productMapping.setProductCd(PRODUCT_CD);

        ProductSubMapping subMapping = new ProductSubMapping();
        subMapping.setStage(TOTAL_STAGE);
        subMapping.setProductSubCd("PRODUCT_SUB_001");

        productMapping.setSubMappings(new ArrayList<>(Arrays.asList(subMapping)));
        group.setProductMappings(new ArrayList<>(Arrays.asList(productMapping)));
        return group;
    }
}