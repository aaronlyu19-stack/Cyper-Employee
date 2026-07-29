package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.req.paging.BasePagingReq;
import cn.caijiajia.payment.common.validator.TransTypeValidator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "签约验卡记录查询入参")
public class SignContractAndValidationCardReq extends BasePagingReq {

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("签约/验卡开始日期")
    @NotNull(message = "签约/验卡开始时间不能为空")
    private Date createdAtBegin;

    @ApiModelProperty("签约/验卡结束日期")
    @NotNull(message = "签约/验卡结束时间不能为空")
    private Date createdAtEnd;

    @ApiModelProperty("商户号")
    private String merchId;

    @ApiModelProperty("支付类型")
    @TransTypeValidator(message = "transType只支持SIGN_CONTRACT，VALIDATION_CARD", transTypes = {TransType.SIGN_CONTRACT,TransType.VALIDATION_CARD})
    private String transType;

    @ApiModelProperty("签约结果")
    private String result;

}
