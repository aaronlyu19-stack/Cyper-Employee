package cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper;

import cn.caijiajia.lendengine.common.req.QueryStageOrdersReq;
import cn.caijiajia.lendengine.lendcommonservice.service.feecalculator.FeeCalculatorTrailService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.GetItemValueReq;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.loantrial.LoanTrialReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class LoanWrapperService {

    @Autowired
    private LoanFeignClientProxyWrapper loanFeignClientProxyWrapper;

    @Autowired
    private LoanOrderFeignClientProxyWrapper loanOrderFeignClientProxyWrapper;

    @Autowired
    private LoanAccountFeignClientProxyWrapper loanAccountFeignClientProxyWrapper;

    @Autowired
    private LoanCustomerClientProxyWrapper loanCustomerClientProxyWrapper;

    @Autowired
    private FeeCalculatorTrailService feeCalculatorTrailService;

    public static final List<String> BILL_BUSINESS_TYPE = com.google.common.collect.Lists.newArrayList(
            BusinessTypeEnum.ENJOY_PAY.name(),
            BusinessTypeEnum.FUN_PAY.name()
    );


    public List<OrdersInfo> getOrders(QueryStageOrdersReq queryStageOrdersReq) {
        Map<String, Object> result =  loanFeignClientProxyWrapper.getStageOrders(queryStageOrdersReq.getUid(), queryStageOrdersReq.getOrderNo(),
                queryStageOrdersReq.getBusinessTypes(), queryStageOrdersReq.getCreationSerial(), queryStageOrdersReq.getIncludePlan(),
                queryStageOrdersReq.getAccountNo(), queryStageOrdersReq.getStatuses(), queryStageOrdersReq.getIncludeCardNo(), queryStageOrdersReq.getChannel());;
        if (result == null) {
            return null;
        }

        List<OrdersInfo> orderInfoList = JSON.parseArray(result.get("orderInfoList").toString(), OrdersInfo.class);
        if (CollectionUtils.isNotEmpty(orderInfoList)) {
            return orderInfoList;
        }

        return null;
    }


    public StageOrdersResp getOrdersInfo(QueryStageOrdersReq queryStageOrdersReq) {
        List<String> orderNoList = null;
        if (!Strings.isNullOrEmpty(queryStageOrdersReq.getOrderNo())) {
            orderNoList = Lists.newArrayList(queryStageOrdersReq.getOrderNo());
        }

        return loanFeignClientProxyWrapper.getOrdersInfo(queryStageOrdersReq.getUid(), queryStageOrdersReq.getBusinessTypes(), orderNoList,
                queryStageOrdersReq.getStatusList(), queryStageOrdersReq.getIncludePlan(), queryStageOrdersReq.getQueryArchivedData());
    }

    public Map<String, Object> getLendItemValues(GetItemValueReq getItemValueReq) {
        return loanFeignClientProxyWrapper.getLendItemValues(getItemValueReq);
    }

    /**
     * 1. 老版本借款路由输入项获取使用
     * 2 单独的「获取优惠券」接口使用
     */
    @Deprecated
    public LoanTrialResp loanTrial(LoanTrialReq loanTrialReq) {
        return feeCalculatorTrailService.loanTrial(loanTrialReq);
    }

    /**
     * 1. 老流程还享花入口重置分期
     */
    @Deprecated
    public cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp lendTrialV2(LoanTrialReq lendTrialReq) {
        return feeCalculatorTrailService.lendTrialV2(lendTrialReq);
    }


    public Map<String, Object> getLendInputParams(String uid) {
        return loanOrderFeignClientProxyWrapper.getLendInputParams(uid);
    }

    /**
     * 费率信息直接由pricing获取
     * 「即accountQueryRespList.get(0).getFeeRateInfoList().get(0).getString("annualFeeRate")字段」
     */
    public List<AccountQueryResp> queryAccounts(AccountQueryReq accountQueryReq) {
        return loanAccountFeignClientProxyWrapper.queryAccounts(accountQueryReq);
    }

    public CustomerResp getCustomerByUid(String uid) {
        return loanCustomerClientProxyWrapper.getCustomerByUid(uid);
    }

    /**
     * 判断账单制
     *
     * @param businessType
     * @return
     */
    public static boolean isBillOrder(String businessType) {
        return BILL_BUSINESS_TYPE.contains(businessType);
    }
}
