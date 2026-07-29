package cn.caijiajia.accountingoperation.common.req.negotiateRepayment;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 14:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "协商还款确认请求体")
public class NegotiateRepayConfirmReq implements Serializable{

    private static final long serialVersionUID = 4009652429298203519L;

    @ApiModelProperty(value = "申请流水号")
    private String bizSerial;
}
