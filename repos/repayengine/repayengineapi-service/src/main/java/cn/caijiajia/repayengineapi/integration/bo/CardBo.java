package cn.caijiajia.repayengineapi.integration.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 卡对象
 *
 * @author: wuqingwu
 * @create: 2025/05/28 20:23
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardBo {

    @ApiModelProperty("发卡行识别码")
    private String cardBin;
    @ApiModelProperty("卡号长度")
    private Integer length;
    @ApiModelProperty("卡名(eg.中银JCB卡金卡)")
    private String cardName;
    @ApiModelProperty("卡类型 CREDIT， DEBI")
    private String cardType;
    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("卡id")
    private String cardId;
    @ApiModelProperty("卡号")
    private String cardNo;
    @ApiModelProperty("客户号")
    private String customerNo;
    @ApiModelProperty("信用卡限额")
    private Integer creditCardLimit;
    @ApiModelProperty("信用卡还款日")
    private String creditCardDueDate;
    @ApiModelProperty("绑定渠道")
    private List<String> bindChannels;
    @ApiModelProperty("手机号")
    private String mobile;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("用户姓名")
    private String name;
    @ApiModelProperty("证件类型")
    private Integer certificateType;
    @ApiModelProperty("证件号")
    private String certificateNo;
}
