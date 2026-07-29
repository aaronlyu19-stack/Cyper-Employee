package cn.caijiajia.lendengine.lendcommonservice.service.lendconfig;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigBo;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigLogBo;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.req.HoldAndFuseBaseReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigBaseReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigReq;
import cn.caijiajia.lendengine.lendcommonservice.domain.TLendHoldConfig;

import java.util.List;

public interface ILendHoldConfigService {

    PagingResult<LendHoldConfigBo> queryHoldConfigs(LendHoldConfigBaseReq lendHoldConfigBaseReq);

    int createHoldConfig(LendHoldConfigReq lendHoldConfigReq);

    int updateHoldConfig(LendHoldConfigReq lendHoldConfigReq);

    LendHoldConfigBo queryHoldConfigByAssetId(String assetProductId, String holdType);

    List<LendHoldConfigLogBo> queryHoldConfigLog(LendHoldConfigBaseReq lendHoldConfigBaseReq);

    boolean isAllOrderHold();

    boolean isDarkPeriod(String bank, String assetId);

    boolean isDarkPeriod(String bank, String assetId, FundConfigLendConfig lendRule);

    void holdByAssetId(HoldAndFuseBaseReq baseReq);

    List<TLendHoldConfig> queryHoldConfigByAssetIds(List<String> assetProductId);

    List<String> queryAllHoldConfigByCache();

    void deleteHoldConfig(Integer id);
}
