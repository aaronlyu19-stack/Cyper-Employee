package cn.caijiajia.channelcore.components.domain.card;

import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.CardTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/9/2 15:32
 */
@NoArgsConstructor
@Data
@Getter
@Setter
@ApiModel("卡信息")
public class CardInfoBo implements Serializable {

    private static final long serialVersionUID = -1195329319395452696L;

    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("渠道uid")
    private String openId;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("卡号")
    private String cardNo;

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

    @ApiModelProperty("证件编号")
    private String  certificateNo;;

    @ApiModelProperty("渠道")
    private String cardChannel;

    @ApiModelProperty("场景")
    private BizSceneEnum sceneCode;

    @ApiModelProperty("限额")
    private Integer creditLimit;

    @ApiModelProperty("信用卡还款日")
    private String repaymentDay;
}
