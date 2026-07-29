package cn.caijiajia.lendengine.lendapply.service.routecache.dto.req;

import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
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
public class LendRouteCacheFetchReq {

    private LendRouteV3Bo lendRouteBo;
}
