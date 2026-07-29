package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.enums.BankSupportEnum;

import java.util.Arrays;
import java.util.Optional;

/**
 * String类型的银行名称转化为BankSupportEnum
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 15:24
 * @Version 1.0
 **/
public abstract class BankSupportEnumUtils {

    /**
     * 根据银行名称获取支持的银行枚举
     *
     * @param bank String型银行名称
     * @return 枚举型银行值
     */
    public static BankSupportEnum getBankSupportEnum(String bank) {
        Optional<BankSupportEnum> optBankSupport = Arrays.asList(BankSupportEnum.values()).stream()
                .filter(bankSupportEnum -> {
                    return bankSupportEnum.toString().equals(bank);
                }).findFirst();
        return optBankSupport.orElse(null);
    }

}
