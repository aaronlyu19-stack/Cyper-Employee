package cn.caijiajia.channelcore.difference.fql.entity.webvo.authority;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @description: 查询鉴权
 * @author: xiajiyun
 * @createDate: 2023-04-06 10:33 上午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlQueryAuthorityRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 6262011993417150958L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;
    /**
     * 合作方授信流水号
     */
    private String creditFlowId;
    /**
     * 场景
     * 1-借款鉴权
     * 2-还款鉴权
     * <p>
     * 参考枚举：SceneEnum
     */
    @NotNull(message = "场景不能为空")
    private Integer scene;
    /**
     * 借款扩展信息
     */
    private ExtTrade exTradeObj;
    private String exTrade;
    /**
     * 还款扩展信息
     */
    private ExtRepay exRepayObj;
    private String exRepay;

    /**
     * 借款扩展信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtTrade {

        /**
         * 借款金额
         */
        private String amount;

        /**
         * 分期数
         */
        @NotNull(message = "分期数不能为空")
        private Integer fqNum;

        /**
         * 用户绑定的银行卡编号
         */
        @NotBlank(message = "用户绑定的银行卡编号不能为空")
        private String cardIndex;

        /**
         * 借款卡号，非渠道传
         */
        private String cardNo;

        /**
         * 优惠券id
         */
        private String discountId;

        /**
         * 借款用途
         */
        private String usage;

    }

    /**
     * 还款扩展信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtRepay {

        /**
         * 分期乐交易单号
         */
        @NotBlank(message = "交易单号不能为空")
        private String fqlOrderId;
        /**
         * 用户绑定的银行卡编号
         */
        @NotBlank(message = "用户绑定的银行卡编号不能为空")
        private String cardIndex;
        /**
         * 合作方交易订单号
         */

        private String partnerOrderId;
        /**
         * 分期编号（当前期数）
         */
        @NotBlank(message = "当前期数不能为空")
        private String fqIndex;
        /**
         * 还款类型
         * 0-正常还
         * 1-提前结清
         */
        @NotBlank(message = "还款类型不能为空")
        private String repayType;

    }


}
