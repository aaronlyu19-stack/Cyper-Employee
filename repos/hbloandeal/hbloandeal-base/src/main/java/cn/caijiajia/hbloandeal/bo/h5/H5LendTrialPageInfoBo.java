package cn.caijiajia.hbloandeal.bo.h5;

import cn.caijiajia.hbloandeal.common.bo.LendUseTypeBo;
import cn.caijiajia.hbloandeal.common.bo.RepayDetailBo;
import cn.caijiajia.hbloandeal.common.bo.UserProfessionVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5 借款试算页面信息
 *
 * @author hh～～
 * @date 2022/2/24 下午1:47
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendTrialPageInfoBo {

    /**
     * 当前步骤
     */
    private String currentStep;

    /**
     * 当前完成比例
     */
    private String completionRatio;

    /**
     * 借款上限
     */
    private Integer lendMaxLimit;

    /**
     * 借款下限
     */
    private Integer lendMinLimit;


    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 期数
     */
    private Integer stage;

    /**
     * 还款方式
     */
    private String repayWay;

    /**
     * 资金方
     */
    private String bank;

    /**
     * 资产方
     */
    private String assetId;

    /**
     * 日利率
     */
    private String dayRate;

    /**
     * 年利率
     */
    private String yearRate;

    /**
     * 总利息
     */
    private Integer totalFee;

    /**
     * h5还款方式列表
     */
    private List<H5RepayWay> h5RepayWayList;

    /**
     * 银行卡列表
     */
    private List<DebitCardInfo> debitCardInfoList;

    /**
     * 借款用途
     */
    private List<LendUseTypeBo> lendUseTypeBoList;

    /**
     * 职业信息
     */
    private List<UserProfessionVo> userProfessionList;

    /**
     * 还款计划信息
     */
    private List<RepayDetailBo.RepayPlanInfo> repayPlanInfo;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DebitCardInfo {

        /**
         * 是否可用
         */
        private Boolean available;

        /**
         * 银行logo
         */
        private String bankLogo;

        /**
         * 银行名称
         */
        private String bankName;

        /**
         * 卡id
         */
        private String cardId;

        /**
         * 是否默认卡
         */
        private Boolean isDefault;

        /**
         * 卡号后四位
         */
        private String shortCardNo;

        /**
         * 完整卡号
         */
        private String cardNo;

        /**
         * 对应银行特有话术
         */
        private String bankSpecificDesc;

        /**
         * 手机号
         */
        private String mobile;

    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class H5RepayWay {

        /**
         * 还款方式编码
         */
        private String repayTypeCode;

        /**
         * 还款方式名称
         */
        private String repayTypeName;

        /**
         * 该种方式还款描述
         */
        private String repayDesc;

        /**
         * 是否默认选中
         */
        private Boolean selectDefault;

        /**
         * 分期信息
         */
        private List<StagInfo> stageInfoMap;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StagInfo {

        /**
         * 默认标记
         */
        private Boolean defaultFlag;

        /**
         * 是否禁用
         */
        private Boolean enable;

        /**
         * 期数key
         */
        private Integer key;

        private String text;

        private String tagText;

    }
}
