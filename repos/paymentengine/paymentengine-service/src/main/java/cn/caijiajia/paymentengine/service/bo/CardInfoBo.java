package cn.caijiajia.paymentengine.service.bo;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.paymentengine.common.enums.UnSupportCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/12 18:42
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardInfoBo {

    /**
     * 发卡行
     */
    private String bankName;

    /**
     * 手机号
     */
    private String bankMobile;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 银行卡ID
     */
    private String cardId;

    private String certificateNo;

    /**
     * 银行卡类型
     */
    private CardType cardType;

    /**
     * 是否还呗默认卡
     */
    private Boolean hbDefaultCard;

    /**
     * 是否资方默认卡
     */
    private Boolean bankDefaultCard;

    /**
     * 是否可用
     */
    private Boolean supported;

    /**
     * 不可用时错误码
     */
    private UnSupportCode unSupportCode;

    /**
     * 绑卡时间
     */
    private Date cardCreateAt;
    /**
     * 更新时间
     */
    private Date cardUpdateAt;
}
