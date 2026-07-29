package cn.caijiajia.payment.global.bo;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 验卡四要素
 *
 * @author liMingLiang
 * @date 2019/11/21
 */
@Data
public class CardVerifyThreeElements {

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "idNo 不能为空")
    private String idNo;

    @NotBlank(message = "name 不能为空")
    private String name;

    private CardTypeEnum cardType;
}
