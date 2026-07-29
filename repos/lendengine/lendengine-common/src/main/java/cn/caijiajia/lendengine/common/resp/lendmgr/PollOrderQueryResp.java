package cn.caijiajia.lendengine.common.resp.lendmgr;

import cn.caijiajia.lendengine.common.bo.lendmgr.PollOrderQueryBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.common.resp<br>
 * Date: 2020-04-13<br>
 * Time: 10:54<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("轮询订单摩卡查询返回")
public class PollOrderQueryResp {

    @ApiModelProperty(value = "总行数")
    private List<PollOrderQueryBo> pollOrderQueryBo;

    @ApiModelProperty(value = "总行数")
    private Long totalCnt;
}
