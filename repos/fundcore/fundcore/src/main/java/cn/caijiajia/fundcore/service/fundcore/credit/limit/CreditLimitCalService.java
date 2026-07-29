package cn.caijiajia.fundcore.service.fundcore.credit.limit;

import cn.caijiajia.fundcore.bo.config.CreditLimitConfig;
import cn.caijiajia.fundcore.configuration.Configs;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 授信额度计算
 *
 * @Author wangjingyuan
 * @Date 2020/10/29 2:33 下午
 * @Version 1.0
 **/
@Slf4j
@Component
public class CreditLimitCalService {


    private static final String BT_AMOUNT = "btAmount";

    private static final String CASH_AMOUNT = "cashAmount";

    private static final String HUGE_AMOUNT = "hugeAmount";
    @Autowired
    private Configs config;

    /**
     * 计算授信额度
     *
     * @param param
     * @return
     */
    public Integer calLimit(String bank, JSONObject param) {
        CreditLimitConfig creditLimitConfig = config.getCreditLimitConfig().get(bank);
        if (creditLimitConfig == null) {
            return null;
        }
        // 代付额度
        Integer btAmount = param.getInteger(BT_AMOUNT);
        // 现金额度
        Integer cashAmount = param.getInteger(CASH_AMOUNT);
        // 大额贷额度
        Integer hugeAmount = param.getInteger(HUGE_AMOUNT);
        int tinyAmount = Math.max((btAmount == null ? 0 : btAmount), (cashAmount == null ? 0 : cashAmount));
        if (tinyAmount == 0) {
            tinyAmount = creditLimitConfig.getTinyAmount();
        }
        return Math.min((tinyAmount + (hugeAmount == null ? 0 : hugeAmount)) * creditLimitConfig.getTimes(),
                creditLimitConfig.getMaxCreditLimit());
    }
}
