package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.bo.AssetSupportStageBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 轻资产排序策略结果
 *
 * @author fuxiaofei
 * at 2022/9/16 2:19 下午
 */
@Data
public class LightSortSparklingResult {

    /**
     * 是否有结果		1：有结果 0：没有结果
     */
    private String loanAllow;

    /**
     * 是否露出资方	1：有结果0：没有结果
     */
    private String appLayout;

    /**
     * 是否露出资方
     */
    private String preloan;

    /**
     * 资方列表
     */
    private List<String> sortBankNameList;

    /**
     * 资方列表
     */
    private List<BanksInfo> bankList;

    /**
     * 资方支持分期信息（策略吐出）
     */
    private List<AssetSupportStageBo> supportStages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BanksInfo {

        /**
         * 资方名称
         */
        private String bsyType;

        /**
         * 还款方式
         */
        private String repayType;

        /**
         * 角标
         */
        private String cornerMark;

        /**
         * 是否可以借款
         */
        private String LoanAllow;

        /**
         * 账户类型TT or TT_CASH
         */
        private String accountType;

        /**
         * 可用额度,策略输出
         */
        private Integer Creditavailablelimit;

        /**
         * 1:还呗试算
         * 0:资方试算
         */
        private Integer repayPlanWay;

        /**
         * 用户年化定价
         * 格式例如:0.2399
         */
        private BigDecimal Rate;


    }
}
