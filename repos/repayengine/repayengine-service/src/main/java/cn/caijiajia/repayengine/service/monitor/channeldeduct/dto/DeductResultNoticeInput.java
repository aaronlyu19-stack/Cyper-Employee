package cn.caijiajia.repayengine.service.monitor.channeldeduct.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductResultNoticeInput {

    @NotBlank(message = "扣款流水号不能为空")
    private String deductSerial;

    @NotNull(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "扣款金额不能为空")
    @Min(value = 0L, message = "扣款金额不允许小于 0")
    private Integer amount;

    @NotNull(message = "扣款渠道不能为空")
    private String channel;

    @NotNull(message = "详细扣款渠道不能为空")
    private String repayChannel;

    @NotNull(message = "扣款时间不能为空")
    private Date deductTime;

    @ApiModelProperty("扣款资方")
    private String bank;

    @ApiModelProperty("订单号，资方扣必传")
    private String orderNo;

    @ApiModelProperty("产品列表")
    private List<String> productList;

    @ApiModelProperty("资方产品id")
    private String assetId;

    @ApiModelProperty("商户号")
    private String merchantId;

    @ApiModelProperty("扩展字段,json格式")
    private String extraInfo;
}
