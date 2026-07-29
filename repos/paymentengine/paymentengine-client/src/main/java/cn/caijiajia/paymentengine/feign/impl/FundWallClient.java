package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.fundwall.common.bo.AssertIdPartnerBo;
import cn.caijiajia.fundwall.common.bo.FundWorkShopPartnerBo;
import cn.caijiajia.fundwall.common.req.GetFundWorkshopPartnerReq;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import cn.caijiajia.paymentengine.wrapper.card.BankAssetBo;
import cn.caijiajia.paymentengine.wrapper.fund.FundAssetInfoBo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 资金相关
 *
 * @author: wuqingwu
 * @create: 2024/12/20 14:23
 */
@Component
@Slf4j
public class FundWallClient {

    @Autowired
    private FundWallFeignClient fundWallFeignClient;

    /**
     * 获取资金包配置信息
     * @param bankAssetBos 资金方信息
     * @return 资金包配置信息
     */
    public List<FundAssetInfoBo> queryFundInfos(List<BankAssetBo> bankAssetBos){
        List<AssertIdPartnerBo> assetReqs = bankAssetBos.stream().map(item -> {
            AssertIdPartnerBo assertIdPartnerBo = new AssertIdPartnerBo();
            assertIdPartnerBo.setBankCode(item.getAssetBank());
            assertIdPartnerBo.setAssetId(item.getAssetId());
            return assertIdPartnerBo;
        }).collect(Collectors.toList());

        List<FundWorkShopPartnerBo> fundWorkshopPartnerInfos = fundWallFeignClient.getFundWorkshopPartnerInfo(GetFundWorkshopPartnerReq.builder().assetIdList(assetReqs).build());
        if(CollectionUtils.isEmpty(fundWorkshopPartnerInfos)){
            return Lists.newArrayList();
        }
        return fundWorkshopPartnerInfos.stream().map(item ->
                FundAssetInfoBo.builder()
                .assetAttribute(item.getAssetAttribute())
                .assetId(item.getAssetId())
                .assetName(item.getAssetName())
                .bankCode(item.getBankCode())
                .bankName(item.getBankName())
                .cooperateModel(item.getCooperateModel())
                .fundAttribute(item.getFundAttribute())
                .isOffLine(item.getIsOffLine())
                .publishStatus(item.getPublishStatus())
                .build())
                .collect(Collectors.toList());
    }
}
