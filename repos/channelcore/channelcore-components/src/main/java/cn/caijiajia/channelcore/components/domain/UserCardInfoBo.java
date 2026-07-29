//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package cn.caijiajia.channelcore.components.domain;

import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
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
public class UserCardInfoBo {

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("银行卡预留手机号")
    private String reservedMobile;
    @ApiModelProperty("证件编号")
    private String  certificateNo;;

    @ApiModelProperty("限额")
    private Integer creditLimit;

    @ApiModelProperty("信用卡还款日")
    private String repaymentDay;

    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("渠道uid")
    private String openId;

    @ApiModelProperty("用户名")
    private String userName;


    @ApiModelProperty("卡号")
    private String cardId;

    @ApiModelProperty("cardType卡类型")
    private CardTypeEnum cardType;

    @ApiModelProperty("银行卡预留手机号")
    private String bankMobile;

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("证件卡类型")
    private Integer certificateType;

    @ApiModelProperty("渠道")
    private String cardChannel;

    @ApiModelProperty("场景")
    private BizSceneEnum sceneCode;
}
