package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * 借款路由结果
 *
 * @author liuchenglong
 * @date 2025-02-20 14:28
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendRouteInfoBO {

    /**
     * 响应码
     */
    private Integer respCode;
    /**
     * 响应信息
     */
    private String respMsg;

    /**
     * 资方
     **/
    private String assetBank;
    /**
     * 资方产品
     **/
    private String assetProductId;
    /**
     * 金额下限
     **/
    private Integer minLend;
    /**
     * 金额上限
     **/
    private Integer maxLend;
    /**
     * 可用额度金额上限
     **/
    private Integer availableMaxLend;
    /**
     * 借款账户类型(API_ASSET,API_LIGHT)
     **/
    private String lendAccountType;
    /**
     * 轻资产资方列表
     **/
    private List<AssetBankBo> banksInfo;
    /**
     * 轻资产是否能借款 0（不可借款）、1（可以借款）
     **/
    private String loanAllow;
    /**
     * 轻资产透传
     **/
    private List<String> resultNo;
    /**
     * 资方期数
     **/
    private List<StageBo> stageList;

    /**
     * 还款方式
     */
    private List<RepayTypeBoV3> repayTypList;

    /**
     * 优惠券ID
     **/
    private String couponId;
    private String uid;
    /**
     * 资方放款模式(断直连)
     **/
    private String fundLendMode;

    /**
     * 可用分期列表
     */
    private List<Integer> enableStages;

    /**
     * 借款路由流水号
     */
    private String routeBizSerial;

    @Getter
    @Setter
    @Accessors(chain = true)
    public static class StageBo {
        /**
         * 期数
         **/
        private Integer stage;
        /**
         * 最小借款金额
         **/
        private Integer min;
        /**
         * 最大借款金额
         **/
        private Integer max;
        /**
         * 默认期数
         **/
        private boolean defaultStage = false;
        /**
         * 是否启动
         **/
        private boolean enable = false;
        /**
         * 角标
         **/
        private String cornerMark;
        /**
         * 推荐语
         **/
        private String recommendRemark;
        private Integer priority;
        /**
         * 是否走权益
         */
        private Indicator chooseRight = Indicator.N;
    }

    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class AssetBankBo {
        /**
         * 轻资产资方资金包
         **/
        private String assetId;
        /**
         * 轻资产资方Code
         **/
        private String bank;
        /**
         * 轻资产资方中文名（例如：中邮消金）
         **/
        private String bankName;
        /**
         * 轻资产资方中文名（例如：中邮消金）
         **/
        private String assetName;
        /**
         * 可用额度
         **/
        private Integer availableLimit;
        /**
         * 最小借款额 （分）
         **/
        private Integer minLoanAmount;
        /**
         * 资方借款状态
         *
         * @see cn.caijiajia.lendengine.common.constant.BankStatusEnum
         */
        private String status;
        /**
         * 还款类型
         **/
        private String repayType;
        /**
         * 角标
         **/
        private String cornerMark;
        /**
         * 期数信息
         **/
        private List<StageBo> stageBos;
        /**
         * 拒绝原因
         * 例如：今日放款额度已用完，立即申请可获得更多其他资方额度
         */
        private String refuseReason;
        /**
         * 是否可用
         **/
        private boolean enable;
        /**
         * 账户类型
         * 例如：TT_CASH
         */
        private String accountType;

        /**
         * 试算途径,SELF：还呗试算;BANK: 资方试算
         */
        private String repayPlanWay;

        /**
         * 用户年化费率,格式：0.2399
         */
        private BigDecimal annualFeeRate;
    }
}
