package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsersDiscountInfo {

    @ApiModelProperty("是否展示的零界利率")
    private String steepCliffRate;

    @ApiModelProperty("还款计划里富文本-优惠券和降息优惠")
    private String richTextAll;

    @ApiModelProperty("还款计划里富文本-优惠券")
    private String richTextCoupon;

    @ApiModelProperty("还款计划里富文本-降息优惠")
    private String richTextLowerRate;

    @ApiModelProperty("优质用户专享")
    private String usersDiscountKey;

    @ApiModelProperty("优质用户专享-富文本")
    private String usersDiscountItem;

    @ApiModelProperty("tag")
    private String tagText;

    @ApiModelProperty("合计优惠")
    private String totalDiscountKey;

    @ApiModelProperty("优质用户专享-例：-47.35元")
    private String totalDiscountItem;

    @ApiModelProperty("优质用户专享")
    private List<DiscountInfo> discountList;

    @ApiModelProperty("降息前值")
    private Float previousRate;

    @ApiModelProperty("降息差值")
    private Float rateDifference;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public  static class DiscountInfo {

        /** key*/
        private String key;

        /** value*/
        private String value;
    }


}
