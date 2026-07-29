package cn.caijiajia.lendengine.common.lendapply.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;


/**
 * @author limingliang
 */
@Data
@ApiModel("借款申请提交请求")
public class LendApplyCommitReq {

    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty(value = "业务流水号，关联交易，幂等")
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @ApiModelProperty(value = "productCd")
    @NotBlank(message = "productCd 不能为空")
    private String productCd;

    @ApiModelProperty(value = "放款方")
    @NotBlank(message = "bank 不能为空")
    private String bank;

    @ApiModelProperty(value = "放款产品")
    @NotBlank(message = "assetId 不能为空")
    private String assetId;

    @ApiModelProperty(value = "借款金额")
    @NotNull(message = "lendAmount 不能为空")
    @Min(1)
    private Integer lendAmount;

    @ApiModelProperty(value = "分期")
    @NotNull(message = "stage 不能为空")
    @Min(1)
    private Integer stage;

    @ApiModelProperty(value = "借款卡Id")
    @NotBlank(message = "lendCardId 不能为空")
    private String lendCardId;

    @ApiModelProperty(value = "还款卡Id")
    private String repayCardId;

    @ApiModelProperty(value = "借款用途")
    private String lendPurpose;

    @ApiModelProperty(value = "年化费率")
    private String annualFeeRate;

    @ApiModelProperty(value = "借款发起渠道")
    @NotBlank(message = "lendSource 不能为空")
    private String lendSource;

    @ApiModelProperty(value = "资方放款模式(断直连tag)")
    private String fundLendMode;

    @ApiModelProperty(value = "扩展字段")
    private Map<String, Object> extField;
}
