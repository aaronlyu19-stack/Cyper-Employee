package cn.caijiajia.paymentengine.common.configuration;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductChannelAndProtocolModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.CardConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 资金配置中心配置
 * @description: 资金配置中心配置
 * @author: wuqingwu
 * @create: 2024/10/12 11:44
 */
@Slf4j
@Component
public class FundConfigCenter {


    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;


    /**
     * 查询资方要求的签约渠道配置列表
     * @param assetBank 资方
     * @param assetId 资金包
     * @return 签约渠道配置列表
     */
    public List<String> querySignChannel(String assetBank, String assetId){
        FundDeductChannelAndProtocolModule fundDeductChannelAndProtocolModule = fundDeductChannelAndProtocolModule(assetBank, assetId);
        if(fundDeductChannelAndProtocolModule != null){
            return fundDeductChannelAndProtocolModule.getFundPaymentSignChannelList();
        }
        return Lists.newArrayList();
    }

    /**
     * 获取借款基础配置信息
     * @param assetBank 资方
     * @param assetId 资金包
     * @return 借款基础配置信息
     */
    public FundBasicConfigModule fundBasicConfigModule(String assetBank, String assetId){
        FundConfigLendConfig lendConfig = getLendConfig(assetBank, assetId);
        if(lendConfig != null){
            return lendConfig.getFundBasicConfigModule();
        }
        return null;
    }

    /**
     * 获取资金方借款规则
     * @param assetBank 资方
     * @param assetId 资金包
     * @return 借款规则
     */
    public FundConfigLendConfig getLendConfig(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getLendConfig(assetBank, assetId);
    }

    /**
     * 获取借款基础配置信息
     * @param assetBank 资方
     * @param assetId 资金包
     * @return 借款基础配置信息
     */
    public FundDeductChannelAndProtocolModule fundDeductChannelAndProtocolModule(String assetBank, String assetId){
        FundConfigFundRepayRule repayRule = getFundRepayRule(assetBank, assetId);
        if(repayRule != null){
            return repayRule.getFundDeductChannelAndProtocolModule();
        }
        return null;
    }
    /**
     * 获取资金方新还款环节规则
     * @param assetBank 资方
     * @param assetId 资金包
     * @return 借款规则
     */
    public FundConfigFundRepayRule getFundRepayRule(String assetBank, String assetId) {
        return fundWorkshopConfigClient.getFundRepayRule(assetBank, assetId);
    }


    /**
     * 获取默认卡配置
     * @param assetBank 资方
     * @param assetId 资金包
     * @return 默认卡配置
     */
    public Boolean queryDefaultCardConfig(String assetBank, String assetId){
        CardConfigModule cardConfigModule = cardConfigModule(assetBank, assetId);
        if(cardConfigModule != null){
            return cardConfigModule.getAssetRepayCardConfig();
        }
        return null;
    }

    /**
     * 获取借款银行卡配置信息
     * @param assetBank 资方
     * @param assetId 资金包
     * @return 银行卡配置信息
     */
    public CardConfigModule cardConfigModule(String assetBank, String assetId){
        FundConfigLendConfig lendConfig = getLendConfig(assetBank, assetId);
        if(lendConfig != null){
            return lendConfig.getCardConfigModule();
        }
        return null;
    }

}
