package cn.caijiajia.channelcore.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 19:23
 */
@Getter
@Setter
public class GetLendResultRequest implements Serializable {

    @ApiModelProperty("借款流水号")
    private String lendSerial;

    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("小贷订单号")
    private String orderNo;


}
