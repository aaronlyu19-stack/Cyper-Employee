package cn.caijiajia.repayengine.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 非足额代扣配置类
 * Created by lizhenjie on 2019/07/17.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotFullWithholdConfig {

    /**
     * 逾期状态列表
     */
    private List<String> overdueStatusList;

    /**
     * 银行列表
     */
    private List<String> bankList;

    /**
     * 用户保存的配置
     */
    private WithholdConfig withholdConfig;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WithholdConfig {

        /**
         * 选择的逾期状态
         */
        private String overdueStatus;

        /**
         * 选择的支持银行
         */
        private String supportBanks;

        /**
         * 最低扣款金额
         */
        private String minDeductionAmount;

        /**
         * 笔数限制
         */
        private int countLimit;

        /**
         * 快鱼UID包含字符 : jxd-
         */
        private String kuaiYuUidMark;

        /**
         * 是否生效
         */
        private boolean effectiveFlag;
    }
}
