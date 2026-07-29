package cn.caijiajia.repayfront.client;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/6/1 15:28
 **/
@Slf4j
@Component
public class AssemblingClient {

    @Autowired
    private AssetAccountClient assetAccountClient;


    public PFProductItem queryProductInfoByProductCd(String productCd) {
        PFProductItem pfProductItem = null;
        try {
            pfProductItem = assetAccountClient.queryProductInfoByProductCd(productCd);
        } catch (RuntimeException re) {
            //do something for RuntimeException
        }
        return pfProductItem;
    }
}
