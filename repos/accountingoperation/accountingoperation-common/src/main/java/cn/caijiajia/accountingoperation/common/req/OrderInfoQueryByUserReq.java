package cn.caijiajia.accountingoperation.common.req;


import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class OrderInfoQueryByUserReq {

    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("手机号")
    private String phoneNum;
    @ApiModelProperty("客户号")
    private String customerNo;
}
