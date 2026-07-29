package cn.caijiajia.accountingoperation.configuration;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 资金归集配置
 * @author : wangzhicheng
 * @create 2024/9/24 7:24 PM
 */
@Getter
@Setter
public class FundCollectConfig {

    /**
     * 资金归集银行信息
     */
    private List<FundCollectBankInfo> fundCollectBankInfoList;

    /**
     * 资金归集时间范围（单位：分钟）
     */
    private int collectRange= 5;

    /**
     * 资方信息
     */
    @Getter
    @Setter
    public static class FundCollectBankInfo{
        /**
         * 银行账户号
         */
       private String accountNo;

        /**
         * 银行编号
         */
        private String bankNo;

        /**
         * 监控账户
         */
        private String logAccount;

    }
}
