package cn.caijiajia.payment.common.configuration.entity;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;

import java.util.List;
import java.util.Map;

/**
 * 跳过数据行首列关键字
 */
@Setter
@Getter
public class AccountTransFileSkipDataRowFlagConfig {

    /**
     * key:bankCode,value:首列值
     */
    private Map<String, List<String>> accountTransFileSkipDataRowFlagMap;

    /**
     * 跳过数据行首列关键字
     *
     * @param accountTransFileSkipDataRowFlagConfig 数据行配置
     * @param bankCode                              银行编码
     * @param dataColumnValue                       业务数据开始行号
     * @return true：跳过，false：不跳过
     */
    public static boolean skipDataRow(AccountTransFileSkipDataRowFlagConfig accountTransFileSkipDataRowFlagConfig, String bankCode, String dataColumnValue) {
        if (accountTransFileSkipDataRowFlagConfig == null || MapUtils.isEmpty(accountTransFileSkipDataRowFlagConfig.getAccountTransFileSkipDataRowFlagMap())) {
            return false;
        }

        Map<String, List<String>> accountTransFileSkipDataRowFlagConfigMap = accountTransFileSkipDataRowFlagConfig.getAccountTransFileSkipDataRowFlagMap();
        if (!accountTransFileSkipDataRowFlagConfigMap.containsKey(bankCode)) {
            return false;
        }

        return accountTransFileSkipDataRowFlagConfigMap.get(bankCode).contains(dataColumnValue);
    }
}
