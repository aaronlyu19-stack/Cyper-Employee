package cn.caijiajia.customercenter.base.resp.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 默认卡查询返回信息
 *
 * @author 黄昊
 * @date 2024/6/3 2:27 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCardQueryResp {

    @ApiModelProperty("卡列表")
    private List<DefaultCard> defaultCardList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DefaultCard {

        @ApiModelProperty("绑定渠道")
        private String bindChannel;

        /**
         * 返回类型是业务默认卡该字段不为空
         */
        @ApiModelProperty("业务类型")
        private String businessType;

        /**
         * 返回类型是资方默认卡该字段不为空
         */
        @ApiModelProperty("资方bank")
        private String assetBank;

        @ApiModelProperty("资金包")
        private String assetId;

        @ApiModelProperty("发卡行")
        private String cardBankName;

        @ApiModelProperty("卡号")
        private String cardNo;

        @ApiModelProperty("卡id")
        private String cardId;

        @ApiModelProperty("资方默认卡")
        private Boolean assertDefault;

        @ApiModelProperty("产品默认卡")
        private Boolean productDefault;

        @ApiModelProperty("是否是本人卡 false代表不是")
        private Boolean cardOwner;

        @ApiModelProperty("客户号")
        private String customerNo;

        @ApiModelProperty("手机号")
        private String mobile;

        @ApiModelProperty("卡类型")
        private String cardType;

        @ApiModelProperty("卡创建时间")
        private Date createdAt;

        @ApiModelProperty("身份证号")
        private String certificateNo;
    }


}
