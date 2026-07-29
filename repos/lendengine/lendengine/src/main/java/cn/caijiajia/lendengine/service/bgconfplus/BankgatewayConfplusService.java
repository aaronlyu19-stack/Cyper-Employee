package cn.caijiajia.lendengine.service.bgconfplus;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.CardTypeCode;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Name: cn.caijiajia.lendengine.service.bgconfplus<br>
 * Date: 2020-01-08<br>
 * Time: 15:13<br>
 *
 * @author zhangzhiwei
 */
@Slf4j
@Service
public class BankgatewayConfplusService {

    @Resource
    private Configs configs;

    @Resource
    private FundConfigService fundConfigService;


    /**
     * 资方支持最小金额
     * 此方法有BUG
     */
    public Integer getMinLendAmount(FundConfigLendConfig lendConfig, Integer stage) {

        List<PeriodAmountMapping> periodAmountMappings = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping()
                .stream()
                .filter(periodAmountMapping -> periodAmountMapping.getPeriod().equals(stage))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(periodAmountMappings)) {
            return periodAmountMappings.get(0)
                    .getMinAmt()
                    .multiply(new BigDecimal(100))
                    .intValue();
        } else {
            //没有匹配的期数，则选择金额最小的那期
            return lendConfig.getFundBasicConfigModule().getPeriodAmountMapping()
                    .stream()
                    .mapToInt(periodAmount -> periodAmount.getMinAmt().intValue())
                    .min()
                    .getAsInt();
        }

    }

    public void amountLimit(FundConfigLendConfig lendRule, Integer lendAmount, Integer seq_no) {
        if ("oneHundred".equals(lendRule.getFundBasicConfigModule().getProgressiveUnit())) {
            if (lendAmount % 10000 != 0) {
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.LEND_AMOUNT_NOT_FOLLOW_RUlE, "借款金额应该是整百", seq_no);
            }
        } else if ("oneYuan".equals(lendRule.getFundBasicConfigModule().getProgressiveUnit())) {
            if (lendAmount % 100 != 0) {
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.LEND_AMOUNT_NOT_FOLLOW_RUlE, "借款金额应该是整数", seq_no);
            }

        }

    }


    /**
     * 随借随还支持对接资金配置中心
     *
     * @return
     */
    public Boolean supportLoanAndPay(String assetBank, String assetProductId) {
        return fundConfigService.supportLoanAndPay(assetBank, assetProductId);
    }

    /**
     * 是否是资金方支持卡列表
     *
     * @param assetBank
     * @param assetProductId
     * @return
     */
    public Boolean supportCards(String assetBank, String assetProductId) {
        FundConfigLendConfig lendConfig = getLendConfig(assetBank, assetProductId);
        //返回空走老逻辑
        return lendConfig == null ? null : lendConfig.getCardConfigModule().getSupportCards();
    }

    /**
     * 是否支持储蓄卡
     *
     * @param assetBank
     * @param assetProductId
     * @return
     */
    public Boolean supportDebitCard(String assetBank, String assetProductId) {
        FundConfigLendConfig lendConfig = getLendConfig(assetBank, assetProductId);
        if (lendConfig == null) {
            //返回空走老逻辑
            return null;
        }
        if (StringUtils.isEmpty(lendConfig.getCardConfigModule().getBankCardType())) {
            return false;
        }
        JSONArray bankCardTypes = JSONArray.parseArray(lendConfig.getCardConfigModule().getBankCardType());
        // 如果两个卡都支持，就返回false
        if (bankCardTypes.contains(CardTypeCode.DEBIT.name().toLowerCase())
                && bankCardTypes.contains(CardTypeCode.CREDIT.name().toLowerCase())) {
            return false;
        }

        return bankCardTypes.contains(CardTypeCode.DEBIT.name().toLowerCase());
    }


    /**
     * 获取lendRule
     *
     * @param assetBank         资方bank 编码
     * @param assetProductId    资方资金包id
     */
    public FundConfigLendConfig getLendConfig(String assetBank, String assetProductId) {
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(assetBank, assetProductId);
        if (lendConfig == null || configs.getConfSwitch() == 0) {
            if (StringUtils.isNotEmpty(assetBank) && StringUtils.isNotEmpty(assetProductId) && lendConfig == null) {
                LELogger.getInstance().logWarn("资金配置中心未配置该资方信息：" + assetBank);
            }
            return null;
        } else {
            return lendConfig;
        }

    }

}
