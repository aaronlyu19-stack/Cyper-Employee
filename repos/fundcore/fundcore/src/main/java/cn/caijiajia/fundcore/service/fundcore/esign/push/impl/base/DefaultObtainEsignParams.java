package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base;

import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Component
public class DefaultObtainEsignParams {

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    protected Configs configs;

    @Autowired
    protected DefaultLprInfoResolveService defaultLprInfoResolveService;

    /** obtain signDay */
    public String getSignDay(Date date, String dateStyle) {
        if (date == null) {
           date = new Date();
        }
        return DateUtils.dateToString(date, DateStyle.valueOf(dateStyle));
    }

    /** obtain contractNoNew, It is generally believed to be a loanApplyNo*/
    public String getContractNoNew(String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (order != null) {
            return order.getTransSerial();
        }
        return StringUtils.EMPTY;
    }
    public String getCapitalPrinciple(String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (order != null) {
            return FeeToMaxUtils.change(Double.parseDouble(MoneyUtil.fen2YuanString(order.getAmount())));
        }
        return StringUtils.EMPTY;
    }
    public String getLoanUse(String comUseType,String bank){
        //资金用途
        List<GetLoanUseResp> loanUseResps = configs.getLoanUseConfig().get(bank);
        if (CollectionUtils.isEmpty(loanUseResps)) {
            loanUseResps = configs.getLoanUseConfig().get("DEFAULT");
        }
        if (CollectionUtils.isNotEmpty(loanUseResps)) {
            String otherKey = "999";
            GetLoanUseResp useResp = loanUseResps.stream().filter(loanUseResp -> loanUseResp.getKey().equals(comUseType)).findFirst()
                    .orElse(loanUseResps.stream().filter(loanUseResp -> loanUseResp.getKey().equals(otherKey)).findFirst()
                            .orElse(GetLoanUseResp.builder().label("个人消费").build()));
            return useResp.getLabel();
        }
        return comUseType;
    }

    /** obtain loanEndDate */
    public String getLoanEndDate(Integer totalStage, String dateStyle) {
        return DateUtils.dateToString(new DateTime().plusMonths(totalStage).toDate(), DateStyle.valueOf(dateStyle));
    }

    /** obtain feeRate，It's usually the interest rate on capital*/
    /**
     *
     *获取资金成本，使用 configurationService.getInterestRate
     * @return
     */
    @Deprecated
    public BigDecimal getFeeRate() {
        String interestRateStr = configs.getFundInterestRate().get(DbKeyThreadlocalStore.getBankThreadLocal());
        return new BigDecimal(interestRateStr).multiply(ContractConstant.HUNDRED);

    }

    /** obtain lprRate , default obtain the lpr are stored in redis from aibank */
    public BigDecimal getLprRate() {
        // LPR浮动费率信息
        LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo("AIBANK");
        String baseRateStr = lprResult.getBaseRate();
        return new BigDecimal(baseRateStr).multiply(ContractConstant.HUNDRED).setScale(2,BigDecimal.ROUND_HALF_DOWN);
    }

    /** get the difference between the feeRate and the lprRate */
    @Deprecated
    public BigDecimal getInterestRate() {
        return getFeeRate().subtract(getLprRate());
    }

    /** obtain bindTime，It's usually the date of successful loan */
    public String getBindTime(String orderNo, String dateStyle) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (order != null) {
            return getSignDay(order.getBizDate(), dateStyle);
        }
        return StringUtils.EMPTY;
    }

}
