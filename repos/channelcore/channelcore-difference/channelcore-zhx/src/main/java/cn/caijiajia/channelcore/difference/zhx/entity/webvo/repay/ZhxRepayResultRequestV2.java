package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
/*还款回调消息*/
public class ZhxRepayResultRequestV2 extends RestFulRequestBody {

    private static final long serialVersionUID = 1L;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道用户ID
     */
    private String userId;

    /**
     * 渠道还款流水号（主动还款存在）
     */
    private String repaymentId;

    /**
     * 资方还款流水号
     */
    private String setlRepayId;
    /**
     * 还款来源
     * 枚举值：
     * APP（还呗APP）
     * AUTO_DEDUCT（系统批扣）
     * AO（线下）
     * CHANNEL_MANUAL（渠道主动还款）
     * OTHER（其它）
     *
     * 补充说明：
     * 1. 如果是还呗app还款，requestSource会传’hbloandeal‘，因此转成 APP；
     * 2. 如果是系统批扣，requestSource会传'autodeduct_'开头（例如：'autodeduct_RD_VIVO），因此转成 AUTO_DEDUCT；
     * 3. 如果是线下还款，requestSource会传 'accountingoperation'，因此转成 AO；
     * 4. 如果是主动还款，reqeustSource会传 '${渠道}' （例如：‘RD_VIVO’)，因此转成 CHANNEL_MANUAL;
     * 5. 以上都不满足转成 OTHER；
     */
    private String repaySource;

    /**
     * 还款状态
     * 枚举值：
     * REPAY_SUCCESS（还款成功）
     * PART_SUCCESS（部分还款成功）
     * REPAY_FAIL（还款失败）
     * PROCESSING（还款扣款中）
     * SUBMIT_FAIL（还款提交失败）
     */
    private String repayStatus;
    /**
    *  扣款失败原始原因
    */
    private String message;

    /**
     * 还款方式
     * 枚举值：
     * AUTO_DEDUCT([系统]自动批扣)
     * MANUAL_REPAY([用户]主动还款)
     * MANUAL_DEDUCT(人工扣款)
     * AO_OFFLINE([数禾对公]线下还款)
     * OUTER_OFFLINE([第三方对公]线下还款)
     *
     * 补充说明：
     * 1. 如果是线下还款，在消息channelcore.queue.repayengine.repayResult 中屏蔽主动还款类型，但是需要处理 还呗app还款；
     * 2. 如果是还呗app还款，需要满足 a、requestSource会传‘hbloandeal’ b、repayWay传‘MANUAL_REPAY’ c、查询不到本地还款流水号。满足以上条件把还款方式转成 MANUAL_DEDUCT；
     */
    private String repayWay;

    /**
     * 还款时间
    */
    private Long resultTime;

    /**
     * 还款卡信息
     */
    private CardInfoBO cardInfoBO;

    /**
     * 还款订单列表
     */
    private List<RepayOrderBO> repayOrderBO;

    /**
     * 还款订单详情。
     * <p>
     * 包含每个还款订单的具体信息，如应还金额、成功还款金额、入账明细等。
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayOrderBO {

        /**
         * 渠道交易流水号
         */
        private String thirdOrderNo;

        /**
         * 还款期数（注意：只有在提前结清场景下还款期数存在多条，多条用逗号隔开）
         */
        private List<Integer> periodNos;

        /**
         * 应还总金额（注意：应还=还款计划应还xx字段总和）
         */
        private Integer amount;

        /**
         * 应还总本金
         */
        private Integer principal;

        /**
         * 应还总利息
         */
        private Integer fee;

        /**
         * 应还总担保费
         */
        private Integer warrantyFee;

        /**
         * 应还总罚息
         */
        private Integer interest;

        /**
         * 应还总滞纳金
         */
        private Integer lateFee;

        /**
         * 应还总提前结清违约金
         */
        private Integer prepaymentFee;

        /**
         * 成功还款总本金
         */
        private Integer successPrincipal;

        /**
         * 成功还款总利息
         */
        private Integer successFee;

        /**
         * 成功还款总担保费
         */
        private Integer successWarrantyFee;

        /**
         * 成功还款总罚息
         */
        private Integer successInterest;

        /**
         * 成功还款总滞纳金
         */
        private Integer successLateFee;

        /**
         * 成功还款总提前结清违约金
         */
        private Integer successPrepaymentFee;

        /**
         * 成功还款总金额
         */
        private Integer successAmount;

        /**
         * 入账明细（注意：入账成功才会有值）
         */
        private List<RepayCreditedDetailBO> repayCreditedDetailBO;

    }

    /**
     * 入账明细详情。
     * <p>
     * 包含每个还款订单的入账明细，如入账成功当前期数、金额、本金等。
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayCreditedDetailBO {

        /**
         * 入账成功当前期数
         */
        private Integer stage;

        /**
         * 实际入账金额
         */
        private Integer repayAmount;

        /**
         * 入账本金
         */
        private Integer principle;

        /**
         * 入账利息
         */
        private Integer fee;

        /**
         * 入账滞纳金
         */
        private Integer lateFee;

        /**
         * 入账罚息
         */
        private Integer interest;

        /**
         * 入账担保费
         */
        private Integer warrantyFee;

        /**
         * 入账提前结清手续费
         */
        private Integer earlySettleFee;

        /**
         * 入账结果时间
         */
        private Long resultTime;

    }

    /**
     * 图片信息
     * <p>
     * 包含每个图片信息，如影像路径、文件名等。
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImageInfoBO {

        /**
         * 影像路径
         */
        private String filePath;

        /**
         * 影像存储桶(bucketName)
         */
        private String bucketName;

        /**
         * 文件名
         */
        private String fileName;

        /**
         * 文件标签
         */
        private String tag;

        /**
         * 文件Base64编码
         */
        private String imgBase64;

    }

    /**
     * 还款卡
     * <p>
     * 包含还款卡信息，如卡号、卡类型等。
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CardInfoBO {

        /**
         * 卡号
         */
        private String cardNo;

        /**
         * 卡类型
         * 枚举值：CreditCard（信用卡）、DebitCard（借记卡）
         */
        private String cardType;

        /**
         * 银行名称
         */
        private String bankName;

    }

}


