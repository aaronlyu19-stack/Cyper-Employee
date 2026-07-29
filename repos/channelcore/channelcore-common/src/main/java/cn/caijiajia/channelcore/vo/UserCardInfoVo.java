//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package cn.caijiajia.channelcore.vo;

import cn.caijiajia.channelcore.constants.enums.CardTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 卡信息
 * @author xiayu
 */
@Getter
@Setter
@ApiModel("卡信息")
public class UserCardInfoVo {

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("cardType卡类型")
    private CardTypeEnum cardType;

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("银行卡预留手机号")
    private String reservedMobile;

    @ApiModelProperty("证件编号")
    private String certificateNo;

    @ApiModelProperty("限额")
    private Integer creditLimit;

    @ApiModelProperty("信用卡还款日")
    private String repaymentDay;

}
