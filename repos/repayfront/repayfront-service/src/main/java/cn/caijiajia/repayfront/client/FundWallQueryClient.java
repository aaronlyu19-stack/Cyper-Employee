package cn.caijiajia.repayfront.client;

import cn.caijiajia.fundwall.common.bo.AssertIdPartnerBo;
import cn.caijiajia.fundwall.common.bo.FundWorkShopPartnerBo;
import cn.caijiajia.fundwall.common.req.GetFundWorkshopPartnerReq;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import cn.caijiajia.repayfront.domain.bo.FundAssetInfoBo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * fundwall查询
 *
 * @author: wuqingwu
 * @create: 2025/01/06 17:28
 */
@Slf4j
@Service
public class FundWallQueryClient {

    @Autowired
    private FundWallFeignClient fundWallFeignClient;


    /**
     * 获取资金包是否已下线配置
     * 异常、获取不到默认返回  false-未下线
     * @param bankName 资方
     * @param assetId 资金包
     * @return 是否已下线
     */
    public boolean checkFundOffline(String bankName,String assetId){
        try {
            //获取配置
            List<FundAssetInfoBo> fundAssetInfoBos = queryFundInfos(bankName, assetId);
            //为空默认为未下线
            if(CollectionUtils.isEmpty(fundAssetInfoBos)){
                return false;
            }
            FundAssetInfoBo fundAssetInfoBo = fundAssetInfoBos.get(0);
            //返回数据为空默认为未下线
            if(fundAssetInfoBo == null ||  fundAssetInfoBo.getIsOffLine() == null){
                return false;
            }

            return fundAssetInfoBo.getIsOffLine();
        } catch (Exception e){
            //异常时默认为未下线
            log.warn("接口获取资金配置信息异常,资金包:{},msg:{}",assetId,e.getMessage());
            return false;
        }

    }



    /**
     * 获取资金包配置信息
     * @param bankName 资方
     * @param assetId 资金包
     * @return 配置信息
     */
    public List<FundAssetInfoBo> queryFundInfos(String bankName,String assetId){
        //请求参数
        AssertIdPartnerBo assertIdPartnerBo = new AssertIdPartnerBo();
        assertIdPartnerBo.setBankCode(bankName);
        assertIdPartnerBo.setAssetId(assetId);
        //远程调用
        List<FundWorkShopPartnerBo> fundWorkshopPartnerInfos = fundWallFeignClient.getFundWorkshopPartnerInfo(GetFundWorkshopPartnerReq.builder()
            .assetIdList(Lists.newArrayList(assertIdPartnerBo)).build());
        //为空时处理
        if(CollectionUtils.isEmpty(fundWorkshopPartnerInfos)){
            return Lists.newArrayList();
        }
        //返回数据转换内部对象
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
