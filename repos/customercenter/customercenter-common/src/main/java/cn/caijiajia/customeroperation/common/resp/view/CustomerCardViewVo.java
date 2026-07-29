package cn.caijiajia.customeroperation.common.resp.view;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 功能:客户卡信息视图响应
 *
 * @author 刘豪
 * @date 2025/12/4
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCardViewVo {

    /**
     * 卡uuid
     */
    @ApiModelProperty("卡uuid")
    private String cardId;

    /**
     * 卡号
     */
    @ApiModelProperty("卡号")
    private String cardNo;


    /**
     * CREDIT， DEBIT
     */
    @ApiModelProperty("卡类型:CREDIT、DEBIT")
    private String cardType;

    /**
     * 银行名称
     */
    @ApiModelProperty("银行名称")
    private String bankName;


    /**
     * 手机号码
     */
    @ApiModelProperty("手机号码")
    private String mobile;

    /**
     * 持有者姓名
     */
    @ApiModelProperty("持有者姓名")
    private String name;


    /**
     * 信用卡额度
     */
    @ApiModelProperty("信用卡额度")
    private Integer creditCardLimit;

    /**
     * 信用卡还款日
     */
    @ApiModelProperty("信用卡还款日")
    private String creditCardDueDate;

    /**
     * 证件号
     */
    @ApiModelProperty("证件号")
    private String certificateNo;

    /**
     * 证件类型
     */
    @ApiModelProperty("证件类型")
    private String certificateType;

    /**
     * 是否属于当前用户
     */
    @ApiModelProperty("是否属于当前用户")
    private Boolean owner;

    /**
     * 是否实名本人卡
     */
    @ApiModelProperty("是否实名本人卡")
    private String cardRealNameType;

    /**
     * 在绑渠道
     */
    @ApiModelProperty("在绑渠道")
    private String bindChannel;

    /**
     * 最早绑定时间
     */
    @ApiModelProperty("最早绑定时间")
    private Date firstBindTime;

    /**
     * 绑卡信息
     */
    @ApiModelProperty("绑卡信息")
    private List<CardBindInfoViewVo> cardBindInfoList;

    @Data
    public static class CardBindInfoViewVo {
        /**
         * 渠道
         */
        @ApiModelProperty("渠道")
        private String channel;

        /**
         * 绑定状态
         */
        @ApiModelProperty("绑定状态")
        private String valid;
        /**
         * 绑卡时间
         */
        @ApiModelProperty("绑卡时间")
        private Date createdAt;
        /**
         * 最近解绑时间
         */
        @ApiModelProperty("最近解绑时间")
        private Date leastUnBindTime;
    }
}
