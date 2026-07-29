package cn.caijiajia.lendengine.lendcommonservice.service.configcommon;

import cn.caijiajia.lendengine.lendcommonservice.bo.StrategyBankInfoBo;

import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.lendcommonservice.service.configcommon<br>
 * Date: 2020-07-24<br>
 * Time: 13:50<br>
 *
 * @author zhangzhiwei
 */
public interface ILendConfigCommonService {

    Boolean isInHoldReservePeriod(String assetId);

    Boolean isInFuseReservePeriod(String assetId);

    /**
     * 处理策略返回
     * @param strategyBankInfoBo
     */
    void handleAction(StrategyBankInfoBo strategyBankInfoBo);

    List<String> inReservePeriodBanks();
}
