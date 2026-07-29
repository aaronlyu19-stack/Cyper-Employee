package cn.caijiajia.paymentengine.common.request;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/07 17:40
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanlanceWithDrawReq {


    @NotBlank
    @ApiModelProperty("唯一流水号")
    private String bizSerial;

    @NotBlank
    @ApiModelProperty("uid")
    private String uid;

    @NotBlank
    @ApiModelProperty("溢缴款账户号")
    private String accountNo;

    @NotNull
    @ApiModelProperty("金额，单位分")
    private Integer amount;

    @ApiModelProperty("交易信息,json结构")
    @NotNull(message = "payInfo 不能为空")
    private JSONObject payInfo;

    @NotBlank
    @ApiModelProperty("请求来源")
    private String requestSource;

}
