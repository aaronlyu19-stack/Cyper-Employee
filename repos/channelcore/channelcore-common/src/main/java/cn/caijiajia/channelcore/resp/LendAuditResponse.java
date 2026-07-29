package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.constants.enums.ContractStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/14 10:31
 */
@NoArgsConstructor
@Getter
@Setter
@ApiModel("借款结果同步响应对象")
public class LendAuditResponse extends BaseResp implements Serializable {

    private static final long serialVersionUID = -6888444133367328374L;

    @ApiModelProperty("借款流水号")
    private String lendSerial;

    @ApiModelProperty("借款状态")
    private String lendStatus;

    @ApiModelProperty("协议同步状态：NOT_SUBMIT(未提交),PROCESSING(提交处理中),SYNC_SUCCESS(协议同步成功),SYNC_FAILURE(协议同步失败)")
    private ContractStatusEnum contractStatusEnum;


    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("小贷订单号")
    private String orderNo;
}
