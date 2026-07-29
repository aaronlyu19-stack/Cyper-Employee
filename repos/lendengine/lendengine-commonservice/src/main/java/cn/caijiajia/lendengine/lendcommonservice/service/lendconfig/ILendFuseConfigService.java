package cn.caijiajia.lendengine.lendcommonservice.service.lendconfig;

import cn.caijiajia.lendengine.common.bo.LendFuseConfigBo;
import cn.caijiajia.lendengine.common.bo.LendFuseConfigLogBo;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigLogBo;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.req.HoldAndFuseBaseReq;
import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigBaseReq;

import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.lendcommonservice.service.lendconfig<br>
 * Date: 2020-07-22<br>
 * Time: 10:05<br>
 *
 * @author zhangzhiwei
 */
public interface ILendFuseConfigService {

    PagingResult<LendFuseConfigBo> queryFuseConfigs(LendFuseConfigReq lendFuseConfigReq);

    int createFuseConfig(LendFuseConfigReq lendFuseConfigReq);

    int updateFuseConfig(LendFuseConfigReq lendFuseConfigReq);

    LendFuseConfigBo queryFuseConfigByAssetId(String assetProductId);

    List<LendFuseConfigLogBo> queryFuseConfigLog(LendFuseConfigReq lendFuseConfigReq);

    void fuseByAssetId(HoldAndFuseBaseReq baseReq);

    boolean isAssetFuse(String assetId);

    void deleteFuseConfig(Integer id);
}
