package cn.caijiajia.channelcore.components.domain.lend;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 19:23
 */
@NoArgsConstructor
@Data
public class GetLendResultBo implements Serializable {

    private static final long serialVersionUID = -7313365789956956418L;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("借款流水号")
    private String lendSerial;


    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("小贷订单号")
    private String orderNo;


}
