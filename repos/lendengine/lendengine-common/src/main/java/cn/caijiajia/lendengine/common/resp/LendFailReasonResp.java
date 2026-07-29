package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.LendFailReasonBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @author GengZhuozhuo
 * @date 2019-04-17
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(description = "放款失败原因")
public class LendFailReasonResp {

    @ApiModelProperty("放款失败原因")
    private List<LendFailReasonBo> lendFailReasons;

}
