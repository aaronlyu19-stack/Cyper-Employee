package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.LendFuseConfigBo;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import io.swagger.annotations.ApiModel;
import lombok.*;

/**
 * Name: cn.caijiajia.lendengine.common.resp<br>
 * Date: 2020-07-17<br>
 * Time: 11:04<br>
 *
 * @author zhangzhiwei
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("熔断查询返回参数")
public class LendFuseConfigResp {

    private PagingResult<LendFuseConfigBo> pagingResult;
}
