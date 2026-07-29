package cn.caijiajia.fundcore.service.fundcore.supplement;

import cn.caijiajia.bankgateway.common.req.SupplementItemsReq;
import cn.caijiajia.bankgateway.common.resp.SupplementItemsResp;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/12
 */
public interface ISupplementQueryService {

    /**
     * 查询补件项
     */
    SupplementItemsResp querySupplementItems(SupplementItemsReq supplementItemsReq);
}
