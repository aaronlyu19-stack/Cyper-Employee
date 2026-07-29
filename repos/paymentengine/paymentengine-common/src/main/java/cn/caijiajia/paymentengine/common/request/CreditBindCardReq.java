package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/24 18:22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditBindCardReq {

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @NotBlank(message = "卡号不能为空")
    @ApiModelProperty("卡号")
    private String cardNo;

    @NotBlank(message = "身份证不能为空")
    @ApiModelProperty("身份证号")
    private String certificateNo;

    @ApiModelProperty("手机号码")
    private String bankMobile;

    @NotBlank(message = "用户姓名不能为空")
    @ApiModelProperty("用户姓名")
    private String userName;

    @ApiModelProperty("信用卡额度")
    private Integer cardLimit;

    @ApiModelProperty("信用卡还款日期")
    private String repayDay;
}
