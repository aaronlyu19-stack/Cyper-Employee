package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.LendEquityBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 借款权益响应
 *
 * @author 付晓飞
 * @date 2025/6/9 20:54
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "借款权益信息")
public class LendEquitiesResp extends LendengineBaseResp {

    @ApiModelProperty(value = "借款权益信息")
    private List<LendEquityBo> lendEquityBo;

}
