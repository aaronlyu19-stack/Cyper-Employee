package cn.caijiajia.channelcoreapi.integration.fundconfig;

import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigFundPartnerBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigLendConfigBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * 资金配置中心关接口委托类
 *
 * @author 黄士民
 * @date 2025/3/5 14:09
 */
public interface IFundConfigDelegator extends IDelegator {

    /**
     * 调用远程服务获取资金方列表
     *
     * @return
     */
    List<FundConfigFundPartnerBO> fundPartnerList();

    /**
     * 获取放款配置
     *
     * @param bank    资方
     * @param assetId 资金包
     * @return 配置
     */
    FundConfigLendConfigBO getLendConfig(String bank, String assetId);

    /**
     * 资金方配置
     *
     * @param bank    资方
     * @param assetId 资金包
     * @return 配置
     */
    FundConfigFundPartnerBO getFundPartnerConfig(String bank, String assetId);
}
