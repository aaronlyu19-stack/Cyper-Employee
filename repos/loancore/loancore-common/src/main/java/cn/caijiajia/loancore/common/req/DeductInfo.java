package cn.caijiajia.loancore.common.req;

import cn.caijiajia.loancore.common.type.DeductWayEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 扣款信息
 */
@Getter
@Setter
@ApiModel("扣款信息")
@Accessors(chain = true)
public class DeductInfo {
    /**
     * 扣款方式
     */
    @ApiModelProperty("扣款方式")
    @NotNull(message = "扣款方式不能为空")
    private DeductWayEnum deductWayEnum;

    /**
     * 扣款渠道
     */
    @ApiModelProperty("扣款渠道")
    @NotNull(message = "扣款渠道不能为空")
    private String deductChannel;

    /**
     * 扣款流水号
     */
    @ApiModelProperty("扣款流水号")
    @NotBlank(message = "扣款流水号不能为空")
    private String deductBizSerialNo;

    /**
     * 扣款商户号
     */
    @ApiModelProperty("扣款商户号")
    private String deductMerchantNo;

    /**
     * 扣款成功时间
     */
    @ApiModelProperty("扣款成功时间")
    @NotNull(message = "扣款成功时间不能为空")
    private Date deductSuccessTime;

    /**
     * 扣款金额
     */
    @ApiModelProperty("扣款金额")
    @NotNull(message = "扣款金额不能为空")
    @Min(value = 1, message = "扣款金额不能小于1")
    private Integer deductAmount;

    /**
     * 扣款分账金额
     */
    @ApiModelProperty("扣款分账金额")
    @Min(value = 0, message = "扣款分账金额不能小于0")
    private Integer deductShareAmount;

    /**
     * 扣款分账方
     */
    @ApiModelProperty("扣款分账方")
    private String deductShareSubject;

    /**
     * 扣款顺序
     */
    @ApiModelProperty(value = "扣款顺序")
    @NotNull(message = "扣款顺序不能为空")
    @JsonProperty
    private Integer order;
}
