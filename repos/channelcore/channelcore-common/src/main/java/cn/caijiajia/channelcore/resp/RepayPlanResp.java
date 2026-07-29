package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.vo.StageOrderVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/14.
 */
@Getter
@Setter
public class RepayPlanResp extends BaseResp {

    @ApiModelProperty("渠道")
    private String channel;


    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("小贷订单号")
    private String orderNo;

    @ApiModelProperty("订单信息")
    private StageOrderVO stageOrder;

}
