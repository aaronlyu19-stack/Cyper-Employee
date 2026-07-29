package cn.caijiajia.payment.domain.bo.userpay.notfullwithhold;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/07/17.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotFullWithholdVo {

    private String id;
    
    /**
     * 逾期状态列表
     */
    private List<String> overdueStatusList;

    /**
     * 银行列表
     */
    private List<String> bankList;

    /**
     * 配置数据
     */
    private WithholdConfigVo withholdConfig;

    @Data
    public static class WithholdConfigVo {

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
         * 是否生效
         */
        private boolean effectiveFlag;
    }
}
