package cn.caijiajia.channelcore.components.domain.lend;


import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.vo.StageOrderVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@Accessors(chain = true)
@ApiModel("借款申请请求对象")
public class LendPlanInfoBo extends BaseInfoBo {
    private static final long serialVersionUID = 1226429091403009998L;

    @ApiModelProperty("借款流水号")
    private String lendSerial;

    @ApiModelProperty("小贷订单号")
    private String orderNo;

    @ApiModelProperty("订单信息")
    private StageOrderBO stageOrder;
}


