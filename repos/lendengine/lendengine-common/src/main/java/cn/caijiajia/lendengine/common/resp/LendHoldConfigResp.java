package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.LendHoldConfigBo;
import cn.caijiajia.lendengine.common.bo.block.BlockLend;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("hold账查询返回参数")
public class LendHoldConfigResp {

    private PagingResult<LendHoldConfigBo> pagingResult;
}
