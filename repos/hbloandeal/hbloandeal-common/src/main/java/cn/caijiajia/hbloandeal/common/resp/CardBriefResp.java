package cn.caijiajia.hbloandeal.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardBriefResp {

    private String bank;
    private String assetId;
    private String bankLogo;
    private String bankName;
    private String cardId;
    private String shortCardNo;
    private String startColor;
    private String endColor;
    private String cardType;
    private String function;
    private Integer isDefault;
    private Integer isGrey = 0;

    /**
     * 是否还呗默认卡
     */
    private Boolean hbDefaultCard;

    /**
     * 是否资方默认卡
     */
    private Boolean bankDefaultCard;

    /**
     * 无缝模式还款卡是否支持
     */
    private Boolean available = true;

    /**
     * 还款卡不可用message
     */
    private String msg;

    /**
     * 实名手机号，需脱敏
     */
    private String mobile;

    /**
     * 单笔最大限额信息
     */
    private String maxLimitMsg;

    /**
     * 单笔最大限额信息说明
     */
    private String maxLimitExplain;

    /**
     * api绑定卡对应的绑定渠道
     */
    private String apiName;

    /**
     * 是否是api绑定卡，即绑定渠道中不存在BT
     */
    private Boolean apiBindCard;

}
