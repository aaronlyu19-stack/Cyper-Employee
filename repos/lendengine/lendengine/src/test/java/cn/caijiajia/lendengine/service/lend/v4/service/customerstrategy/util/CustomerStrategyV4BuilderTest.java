package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.util;

import cn.caijiajia.campaignconf.common.vo.PeriodVo;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.campaignloan.common.resp.RepaymentMethodResp;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.lendengine.common.bo.PeriodBo;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;

/**
 * @author limingliang
 */
public class CustomerStrategyV4BuilderTest {

    @Test
    public void buildCustomerStrategyV2RpcRespNormal() {
        Assert.assertNotNull(CustomerStrategyV4Builder.buildCustomerStrategyV2RpcRespNormal(new CommonResp()));
    }

    @Test
    public void buildCustomerStrategyV2RpcRespFuse() {
        Assert.assertNotNull(CustomerStrategyV4Builder.buildCustomerStrategyV2RpcRespFuse(new CommonResp(), new HttpClientException("测试用异常")));
    }

    @Test
    public void buildCustomerStrategyV4RespNoConfig() {
        Assert.assertNotNull(CustomerStrategyV4Builder.buildCustomerStrategyV4RespNoConfig());
    }

    @Test
    public void buildCustomerStrategyV4RespNoLimit() {
        CustomerStrategyV4RpcResp resp = new CustomerStrategyV4RpcResp();
        Assert.assertNotNull(CustomerStrategyV4Builder.buildCustomerStrategyV4RespNoLimit(null));

        CommonResp commonResp = new CommonResp();
        resp.setCommonResp(commonResp);
        Assert.assertNotNull(CustomerStrategyV4Builder.buildCustomerStrategyV4RespNoLimit(commonResp));

        LoanPlanResp loanPlanResp = new LoanPlanResp();
        commonResp.setData(JSON.parseObject(JSON.toJSONString(loanPlanResp)));
        Assert.assertNotNull(CustomerStrategyV4Builder.buildCustomerStrategyV4RespNoLimit(commonResp));

        loanPlanResp.setMinLoanAmount(1L);
        commonResp.setData(JSON.parseObject(JSON.toJSONString(loanPlanResp)));
        Assert.assertNotNull(CustomerStrategyV4Builder.buildCustomerStrategyV4RespNoLimit(commonResp));

        loanPlanResp.setLoanPlan(new ArrayList<>());
        RepaymentMethodResp repaymentMethodResp = new RepaymentMethodResp();
        repaymentMethodResp.setPriority(1);

        PeriodVo periodBo = new PeriodVo();
        periodBo.setLoanAmountLimitMax(5L);
        periodBo.setLoanAmountLimitMin(1L);
        periodBo.setPriority(Byte.valueOf("1"));
        periodBo.setPattern(Byte.valueOf("1"));
        repaymentMethodResp.setRecommendedPeriodList(Lists.newArrayList(periodBo));
        repaymentMethodResp.setOptionalPeriodList(Lists.newArrayList(periodBo));
        loanPlanResp.setLoanPlan(Lists.newArrayList(repaymentMethodResp));
        loanPlanResp.setAvailableLimit(100L);
        commonResp.setData(JSON.parseObject(JSON.toJSONString(loanPlanResp)));
        CustomerStrategyV4Builder.buildCustomerStrategyV4RespNormal(commonResp);
    }
}