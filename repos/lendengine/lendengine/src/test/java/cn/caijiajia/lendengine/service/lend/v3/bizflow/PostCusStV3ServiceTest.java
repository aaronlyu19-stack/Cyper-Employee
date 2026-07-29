package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.RepaymentMethodResp;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.CustomerStrategyBoV3;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.sunline.common.spring.SpringContextUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections.CollectionUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class PostCusStV3ServiceTest {

    @Mock
    protected Configs configs;
    @InjectMocks
    private PostCusStV3Service postCusStV3Service;
    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;
    @InjectMocks
    private CusStrategyV3Service cusStrategyV3Service;
    @InjectMocks
    private PostFundAdV3Service postFundAdV3Service;
    @Mock
    private CustomerStrategyV4Service customerStrategyV4Service;
    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;
    @Mock
    private ConfigFunctions configFunctions;

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private KafkaLendCostProducer kafkaLendCostProducer;

    private String limitReturn = "[{\"accountExtendResp\":{},\"accountNo\":\"0112121783404\",\"accountStatus\":\"ACTIVE\",\"assetsType\":\"HEAVY\",\"availableLimit\":500000,\"businessType\":\"CASH\",\"businessTypeName\":\"现金分期-重\",\"channel\":\"HNB\",\"createdDate\":1608284753000,\"customerAvailableAcl\":500000,\"customerCreditAcl\":900000,\"frozen\":false,\"leafAccount\":true,\"lightAvailableAcl\":0,\"lightCreditAcl\":0,\"limit\":900000,\"limitType\":\"CYCLE\",\"parentBusinessType\":\"CASH_LV2\",\"riskAvailableAcl\":500000,\"riskCreditAcl\":900000,\"uid\":\"1fa3f73d-a41a-4360-a7fd-ed22766d9ea2\",\"usedLimit\":400000}]";

    public static ProcessResult doProcess(ProcessContext<LendRouteContextV3> processContext, BizFlowLendService service) {
        System.out.println(service.getBizNodeName());
        try {
            return service.doProcessAction(processContext, processContext.getRequestParam());
        } catch (Exception e) {
            e.printStackTrace();
            return ProcessResult.builder().processExecStatus(BizFlowStatus.ERROR).build();
        }
    }

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        when(creditAccountFeignClient.listLimitsV1(any())).thenReturn(JSON.parseArray(limitReturn, GetLimitResp.class));
        Field field = null;
        try {
            field = SpringContextUtil.class.getDeclaredField("applicationContext");
            field.setAccessible(true);
            field.set(null, applicationContext);
        } catch (Exception e) {
            e.printStackTrace();
        }
        when(applicationContext.getBean(KafkaLendCostProducer.class)).thenReturn(kafkaLendCostProducer);

    }

    @Test
    public void testDoProcessAction() {
        Map<String, LendRule> lendRuleMap = new HashMap<>();
        LendRule rule = BizFlowTestUtil.getRule();
        lendRuleMap.put("HTBANK-HTBANK", rule);
        lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
        lendRuleMap.put("JDJR-JDJR_ZSPH", rule);
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        CustomerStrategyV4RpcResp resp = new CustomerStrategyV4RpcResp();
        CustomerStrategyBoV3 cusStrategy = BizFlowTestUtil.getCusStrategy();
        resp.setCommonResp(new CommonResp());
        resp.getCommonResp().setCode(200);
        resp.getCommonResp().setData(JSON.parseObject(JSON.toJSONString(cusStrategy.getSourceLoanPlanResp())));
        when(customerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(any())).thenReturn(resp);
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 context = processContext.getRequestParam();
        context.getFundInfoV3().setProcessAfterAdmission(Arrays.asList("HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN"));
        postFundAdV3Service.buildStage(context);
        // 客群
        when(configFunctions.isSwitchOnV2(any(), any())).thenReturn(true);
        ProcessResult process = doProcess(processContext, cusStrategyV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                context.getCustomerStrategyV3Bo().getSourceLoanPlanResp() != null);

        // 客群后置
        process = doProcess(processContext, postCusStV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty(context.getCustomerStrategyV3Bo().getSourceRepaymentMethodRespList()));

        List<RepaymentMethodResp> repaymentMethodRespList = cusStrategy.getSourceLoanPlanResp().getLoanPlan();
        RepaymentMethodResp repaymentMethodResp = new RepaymentMethodResp();
        BeanUtils.copyProperties(repaymentMethodRespList.get(0), repaymentMethodResp);
        repaymentMethodResp.setRepaymentMethodCode(RepaymentEnum.FREE_REPAY.name());
        repaymentMethodResp.setRepaymentMethodName(RepaymentEnum.FREE_REPAY.getCaption());
        repaymentMethodResp.setPriority(2);
        repaymentMethodResp.setProductCd("CASH_FREE_REPAY");
        repaymentMethodRespList.add(repaymentMethodResp);
        resp.getCommonResp().setData(JSON.parseObject(JSON.toJSONString(cusStrategy.getSourceLoanPlanResp())));
        when(customerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(any())).thenReturn(resp);
        JSONArray jsonArray = JSON.parseArray(rule.getFinancialProducts());
        jsonArray.add("CASH_FREE_REPAY");
        rule.setFinancialProducts(JSON.toJSONString(jsonArray));
        // 灵活还款
        doProcess(processContext, cusStrategyV3Service);
        process = doProcess(processContext, postCusStV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty(context.getCustomerStrategyV3Bo().getSourceRepaymentMethodRespList()));
    }

}