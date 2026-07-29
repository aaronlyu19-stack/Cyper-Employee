package cn.caijiajia.lendengine.lendapply.service.routecache.dto.req;

import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendRouteCacheSaveReq {

    private LendRouteContextV3 lendRouteContextV3;

}
