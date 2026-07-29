package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/5/19 14:29
 **/
@Component
public class AssemblingEngineClient {

    @Autowired
    private AssetAccountClient assetAccountClient;

    /**
     * 查询额度账户类型
     *
     * @param productCd
     * @param channel
     * @return
     */
    public String queryLimitAccountType(String productCd, String channel) {
        return assetAccountClient.queryAssetAccount(productCd, channel);
    }

    /**
     * 根据productCd获取产品信息
     * @param productCd
     * @return
     */
    public PFProductItem queryProductInfoByProductCd(String productCd){
        return assetAccountClient.queryProductInfoByProductCd(productCd);
    }
}
