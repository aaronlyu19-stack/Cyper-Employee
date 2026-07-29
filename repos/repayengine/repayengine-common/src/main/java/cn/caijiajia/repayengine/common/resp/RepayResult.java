package cn.caijiajia.repayengine.common.resp;

import com.google.common.base.Enums;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("repay响应对象")
public class RepayResult {

    @ApiModelProperty(value = "错误码")
    private String specialStatus;

    @ApiModelProperty(value = "处理结果")
    private Result result;

    @ApiModelProperty(value = "返回信息")
    private String message;

    @ApiModelProperty(value = "第三方支付流水")
    private String thirdPartySerial;

    @ApiModelProperty(value = "下游应用交易流水号")
    private String tradeNo;

    @ApiModelProperty(value = "成功金额")
    private Integer successAmount;

    @ApiModelProperty(value = "扣款渠道")
    private String repayChannel;


    public enum Result {
        SUCCESS,
        PART_SUCCESS,
        FAILED,
        UNKNOWN;

        public static Result value(String value) {
            return Enums.getIfPresent(Result.class, value).orNull();
        }
    }
}
