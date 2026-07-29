package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.util;

import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.lendengine.common.bo.CustomerStrategyBoV3;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;

/**
 * @author limingliang
 */
public class CustomerStrategyV4Builder {

    private CustomerStrategyV4Builder() {
    }

    public static CustomerStrategyV4RpcResp buildCustomerStrategyV2RpcRespNormal(CommonResp commonResp) {
        CustomerStrategyV4RpcResp customerStrategyV4RpcResp = new CustomerStrategyV4RpcResp();
        customerStrategyV4RpcResp.setCommonResp(commonResp);
        customerStrategyV4RpcResp.setServiceFuseInfo(HttpFuseUtils.buildFuseInfoNormal());
        return customerStrategyV4RpcResp;
    }

    public static CustomerStrategyV4RpcResp buildCustomerStrategyV2RpcRespFuse(CommonResp commonResp, Exception e) {
        CustomerStrategyV4RpcResp customerStrategyV4RpcResp = new CustomerStrategyV4RpcResp();
        customerStrategyV4RpcResp.setCommonResp(commonResp);
        customerStrategyV4RpcResp.setServiceFuseInfo(HttpFuseUtils.buildFuseInfoExceptionDownGrade(e));
        return customerStrategyV4RpcResp;
    }

    public static CustomerStrategyV4Resp buildCustomerStrategyV4RespNoConfig() {
        CustomerStrategyV4Resp customerStrategyV4Resp = new CustomerStrategyV4Resp();
        customerStrategyV4Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.FAIL_NO_CONFIG);
        return customerStrategyV4Resp;
    }

    public static CustomerStrategyV4Resp buildCustomerStrategyV4RespNoLimit(CommonResp commonResp) {
        CustomerStrategyV4Resp customerStrategyV4Resp = new CustomerStrategyV4Resp();
        customerStrategyV4Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.FAIL_NO_LIMIT);

        if (commonResp != null) {
            JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect));
            LoanPlanResp loanPlanResp = JSON.toJavaObject(jsonObject, LoanPlanResp.class);
            if (loanPlanResp != null && loanPlanResp.getMinLoanAmount() != null) {
                customerStrategyV4Resp.setMinLend(loanPlanResp.getMinLoanAmount().intValue());
            }
        }

        return customerStrategyV4Resp;
    }

    public static CustomerStrategyV4Resp buildCustomerStrategyV4RespNormal(CommonResp commonResp) {
        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect));
        LoanPlanResp loanPlanResp = JSON.toJavaObject(jsonObject, LoanPlanResp.class);

        CustomerStrategyBoV3 customerStrategy = new CustomerStrategyBoV3();
        customerStrategy.setSourceLoanPlanResp(loanPlanResp);
        CustomerStrategyV4ResultProcessor.parseCustomerStrategy(customerStrategy);

        CustomerStrategyV4Resp customerStrategyV4Resp = new CustomerStrategyV4Resp();
        customerStrategyV4Resp.setMinLend(customerStrategy.getMinLendAmount());
        customerStrategyV4Resp.setMaxLend(customerStrategy.getMaxLendAmount());
        customerStrategyV4Resp.setRepayTypeList(customerStrategy.getProcessRepayTypes());
        customerStrategyV4Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.SUCCESS);
        return customerStrategyV4Resp;
    }

}
