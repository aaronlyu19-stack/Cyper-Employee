package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 产品工厂配置相关类
 */
@Component
public class ProductConfigService {

    @Autowired
    private AssetAccountClient assetAccountClient;

    public boolean isFreeRepayProduct(String productCd) {
        CjjClientPreconditions.checkArgument(StringUtils.isNotBlank(productCd),"productCd不允许为空");
        PFProductItem pfProductItem = assetAccountClient.queryProductInfoByProductCd(productCd);
        String supportAnyRepayInd = pfProductItem.getSupportAnyRepayInd();
        return Indicator.Y.name().equals(supportAnyRepayInd);
    }
}
