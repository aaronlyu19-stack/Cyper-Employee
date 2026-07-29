package cn.caijiajia.loancore.component.service;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.req.DeductInfo;
import cn.caijiajia.loancore.common.req.DeductReq;
import cn.caijiajia.loancore.common.type.DeductWayEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.bo.repay.DeductBO;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.service.deduct.DeductService;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class DeductServiceTest extends BaseTestWithoutSpring {
    @InjectMocks
    private DeductService deductService;
    @Mock
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Mock
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    @Mock
    private Configs configs;

    @Test
    public void deductIncome(){
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it -> new SystemStatusDO().setOrg("SHUHE")
                .setBusinessDate(LocalDate.now()).setProcessDate(LocalDate.now()));
        ReflectionTestUtils.setField(deductService, "dailyRepositoryProxy", dailyRepositoryProxy);
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        DeductBO deductReq = new DeductBO();
        deductReq.setUid("test");

        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);

        deductInfo.setDeductChannel("BAOFU");
        deductInfo.setDeductBizSerialNo(SimpleUUIDUtils.generator());
        deductInfo.setDeductMerchantNo("M001");
        deductInfo.setDeductSuccessTime(new Date());
        deductInfo.setDeductAmount(100);
        deductInfo.setDeductShareAmount(20);
        deductReq.setDeductInfoList(Lists.newArrayList(deductInfo));
        List<LoanCodeDO> loanCodeDOS = deductService.deductIncome(deductReq);
        Assert.assertEquals(2, loanCodeDOS.size());
        List<String> collect = loanCodeDOS.stream().map(LoanCodeDO::getLoanCode).collect(Collectors.toList());
        Assert.assertTrue(collect.contains(DeductService.DEDUCT_CODE));
        Assert.assertTrue(collect.contains(DeductService.SHARE_CODE));

    }

    @Test
    public void testReqCopy(){
        DeductReq req = JSONObject.parseObject("{\"uid\":\"xxx\",\"deductInfoList\":[{\"deductWayEnum\":\"THIRD_PAY_DEDUCT\",\"deductChannel\":\"aaaa\",\"deductBizSerialNo\":\"aaaa\",\"deductSuccessTime\":\"2024-11-01\",\"deductAmount\":10,\"order\":1}]}", DeductReq.class);
        DeductBO deductBO = RepayMapper.INSTANCE.convertDeduct(req);
        System.out.println(JSONObject.toJSONString(deductBO));
    }

    @Test
    public void deductIncome_NormalCase() {
        // 设置mock行为
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it ->
                new SystemStatusDO().setOrg("SHUHE")
                        .setBusinessDate(LocalDate.now())
                        .setProcessDate(LocalDate.now()));
        ReflectionTestUtils.setField(deductService, "dailyRepositoryProxy", dailyRepositoryProxy);
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        // 构造测试数据
        DeductBO deductReq = new DeductBO();
        deductReq.setUid("test");
        deductReq.setBuybackDeduct(Indicator.N);
        deductReq.setCompensateDeduct(Indicator.N);

        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);
        deductInfo.setDeductChannel("BAOFU");
        deductInfo.setDeductBizSerialNo(SimpleUUIDUtils.generator());
        deductInfo.setDeductMerchantNo("M001");
        deductInfo.setDeductSuccessTime(new Date());
        deductInfo.setDeductAmount(100);
        deductInfo.setDeductShareAmount(20);
        deductReq.setDeductInfoList(Lists.newArrayList(deductInfo));

        // 执行测试
        List<LoanCodeDO> loanCodeDOS = deductService.deductIncome(deductReq);

        // 验证结果
        Assert.assertEquals(2, loanCodeDOS.size());
        List<String> collect = loanCodeDOS.stream().map(LoanCodeDO::getLoanCode).collect(Collectors.toList());
        Assert.assertTrue(collect.contains("9020")); // DEDUCT_CODE
        Assert.assertTrue(collect.contains("9022")); // SHARE_CODE

        // 验证事件类型
        List<String> events = loanCodeDOS.stream().map(LoanCodeDO::getEvent).collect(Collectors.toList());
        Assert.assertTrue(events.contains(LoanEventEnum.DEDUCT.name()));
    }

    @Test
    public void deductIncome_WithNullLoanCodeConfigMap() {
        // 设置mock行为
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it ->
                new SystemStatusDO().setOrg("SHUHE")
                        .setBusinessDate(LocalDate.now())
                        .setProcessDate(LocalDate.now()));
        ReflectionTestUtils.setField(deductService, "dailyRepositoryProxy", dailyRepositoryProxy);
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        // loanCodeConfigMap返回null，触发调用queryLoanCodeConfigMap
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        // 构造测试数据
        DeductBO deductReq = new DeductBO();
        deductReq.setUid("test");
        deductReq.setBuybackDeduct(Indicator.N);
        deductReq.setCompensateDeduct(Indicator.N);
        // 故意不设置loanCodeConfigMap，测试null情况

        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);
        deductInfo.setDeductChannel("BAOFU");
        deductInfo.setDeductBizSerialNo(SimpleUUIDUtils.generator());
        deductInfo.setDeductMerchantNo("M001");
        deductInfo.setDeductSuccessTime(new Date());
        deductInfo.setDeductAmount(100);
        deductInfo.setDeductShareAmount(20);
        deductReq.setDeductInfoList(Lists.newArrayList(deductInfo));

        // 执行测试
        List<LoanCodeDO> loanCodeDOS = deductService.deductIncome(deductReq);

        // 验证结果
        Assert.assertEquals(2, loanCodeDOS.size());
        Mockito.verify(loanCodeRepositoryProxy).queryLoanCodeConfigMap();
    }

    @Test
    public void deductIncome_CompensateDeductCase() {
        // 设置mock行为
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it ->
                new SystemStatusDO().setOrg("SHUHE")
                        .setBusinessDate(LocalDate.now())
                        .setProcessDate(LocalDate.now()));
        ReflectionTestUtils.setField(deductService, "dailyRepositoryProxy", dailyRepositoryProxy);
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        // 构造测试数据 - 代偿扣款
        DeductBO deductReq = new DeductBO();
        deductReq.setUid("test");
        deductReq.setBuybackDeduct(Indicator.N);
        deductReq.setCompensateDeduct(Indicator.Y); // 设置为代偿扣款

        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);
        deductInfo.setDeductChannel("BAOFU");
        deductInfo.setDeductBizSerialNo(SimpleUUIDUtils.generator());
        deductInfo.setDeductMerchantNo("M001");
        deductInfo.setDeductSuccessTime(new Date());
        deductInfo.setDeductAmount(100);
        deductInfo.setDeductShareAmount(null); // 不分账
        deductReq.setDeductInfoList(Lists.newArrayList(deductInfo));

        // 执行测试
        List<LoanCodeDO> loanCodeDOS = deductService.deductIncome(deductReq);

        // 验证结果
        Assert.assertEquals(1, loanCodeDOS.size());
        Assert.assertEquals(LoanEventEnum.REPAY_COMPENSATE.name(), loanCodeDOS.get(0).getEvent());
    }

    @Test
    public void deductIncome_BuybackDeductCase() {
        // 设置mock行为
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it ->
                new SystemStatusDO().setOrg("SHUHE")
                        .setBusinessDate(LocalDate.now())
                        .setProcessDate(LocalDate.now()));
        ReflectionTestUtils.setField(deductService, "dailyRepositoryProxy", dailyRepositoryProxy);
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        // 构造测试数据 - 回购扣款
        DeductBO deductReq = new DeductBO();
        deductReq.setUid("test");
        deductReq.setBuybackDeduct(Indicator.Y); // 设置为回购扣款
        deductReq.setCompensateDeduct(Indicator.N);

        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);
        deductInfo.setDeductChannel("BAOFU");
        deductInfo.setDeductBizSerialNo(SimpleUUIDUtils.generator());
        deductInfo.setDeductMerchantNo("M001");
        deductInfo.setDeductSuccessTime(new Date());
        deductInfo.setDeductAmount(100);
        deductInfo.setDeductShareAmount(null); // 不分账
        deductReq.setDeductInfoList(Lists.newArrayList(deductInfo));

        // 执行测试
        List<LoanCodeDO> loanCodeDOS = deductService.deductIncome(deductReq);

        // 验证结果
        Assert.assertEquals(1, loanCodeDOS.size());
        Assert.assertEquals("9032", loanCodeDOS.get(0).getLoanCode()); // BUYBACK_DEDUCT_CODE
    }

    @Test
    public void deductIncome_EmptyDeductInfoList() {
        // 设置mock行为
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it ->
                new SystemStatusDO().setOrg("SHUHE")
                        .setBusinessDate(LocalDate.now())
                        .setProcessDate(LocalDate.now()));
        ReflectionTestUtils.setField(deductService, "dailyRepositoryProxy", dailyRepositoryProxy);
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        // 构造测试数据 - 空的deductInfo列表
        DeductBO deductReq = new DeductBO();
        deductReq.setUid("test");
        deductReq.setBuybackDeduct(Indicator.N);
        deductReq.setCompensateDeduct(Indicator.N);
        deductReq.setDeductInfoList(Lists.newArrayList()); // 空列表

        // 执行测试
        List<LoanCodeDO> loanCodeDOS = deductService.deductIncome(deductReq);

        // 验证结果
        Assert.assertEquals(0, loanCodeDOS.size());
    }

    @Test
    public void deductIncome_WithoutShareAmount() {
        // 设置mock行为
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it ->
                new SystemStatusDO().setOrg("SHUHE")
                        .setBusinessDate(LocalDate.now())
                        .setProcessDate(LocalDate.now()));
        ReflectionTestUtils.setField(deductService, "dailyRepositoryProxy", dailyRepositoryProxy);
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        // 构造测试数据 - 不分账情况
        DeductBO deductReq = new DeductBO();
        deductReq.setUid("test");
        deductReq.setBuybackDeduct(Indicator.N);
        deductReq.setCompensateDeduct(Indicator.N);

        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);
        deductInfo.setDeductChannel("BAOFU");
        deductInfo.setDeductBizSerialNo(SimpleUUIDUtils.generator());
        deductInfo.setDeductMerchantNo("M001");
        deductInfo.setDeductSuccessTime(new Date());
        deductInfo.setDeductAmount(100);
        deductInfo.setDeductShareAmount(null); // 不分账
        deductReq.setDeductInfoList(Lists.newArrayList(deductInfo));

        // 执行测试
        List<LoanCodeDO> loanCodeDOS = deductService.deductIncome(deductReq);

        // 验证结果
        Assert.assertEquals(1, loanCodeDOS.size());
        Assert.assertEquals("9020", loanCodeDOS.get(0).getLoanCode()); // 只有扣款代码
    }

}
