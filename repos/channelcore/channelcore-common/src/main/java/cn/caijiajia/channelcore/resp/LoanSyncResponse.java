package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 订单同步应对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Getter
@Setter
@ApiModel("订单同步应对象")
public class LoanSyncResponse extends BaseResp {

    @ApiModelProperty("用户注销状态枚举")
    private LoanSyncStatus status;
}
