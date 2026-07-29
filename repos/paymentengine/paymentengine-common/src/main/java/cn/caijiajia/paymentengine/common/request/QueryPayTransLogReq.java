package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.paymentengine.common.enums.PayBizTypeCode;
import cn.caijiajia.paymentengine.common.enums.PayResultEnum;
import cn.caijiajia.paymentengine.common.request.base.BasePagingReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 卡交易记录查询请求
 * @author: wuqingwu
 * @create: 2024/06/14 17:03
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "卡交易记录查询请求")
public class QueryPayTransLogReq extends BasePagingReq {

    @ApiModelProperty("uid")
    @NotBlank(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty("交易类型")
    @NotNull(message = "交易类型不能为空,目前只支持 BALANCE_WITHDRAW")
    private PayBizTypeCode payType;

    @ApiModelProperty("交易结果")
    private PayResultEnum payResult;
}
