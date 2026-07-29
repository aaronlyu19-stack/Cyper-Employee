package cn.caijiajia.hbloandeal.card.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;

/**
 * 功能描述：信用卡绑卡设置
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/10/29 4:35 下午
 */
@Data
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreditBindReq extends BankInfoReq{

    @ApiModelProperty("场景码")
    private String scene;

    @ApiModelProperty("信用卡持卡人姓名")
    private String name;

    @NotBlank(message = "信用卡号不能为空")
    @ApiModelProperty("信用卡卡号")
    private String cardNo;

    @ApiModelProperty("信用卡还款日期")
    private Integer repayDay;

    @ApiModelProperty("信用卡还款日是否需要提醒")
    private boolean creditRepayDayRemind;

}
