package cn.caijiajia.payment.global.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 验卡四要素
 *
 * @author liMingLiang
 * @date 2019/11/21
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CardVerifyFourElements extends CardVerifyThreeElements {

    @NotBlank(message = "mobile 不能为空")
    private String mobile;
}
