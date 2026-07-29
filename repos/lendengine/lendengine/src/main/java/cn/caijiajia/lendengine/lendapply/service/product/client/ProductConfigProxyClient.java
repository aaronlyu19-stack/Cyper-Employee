package cn.caijiajia.lendengine.lendapply.service.product.client;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.assemblingengine.configclient.client.ProductConfigClient;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 内部类，禁止外部业务使用
 *
 * @author limingliang
 */
@Component
public class ProductConfigProxyClient {

    @Autowired
    private ProductConfigClient productConfigClient;

    @Autowired
    private AssetAccountClient assetAccountClient;

    public Optional<PFProductItem> fetchPfProductByProductCd(String productCd) {
        Map<String, PFProductItem> map = productConfigClient.productConf();
        return Optional.ofNullable(map.get(productCd));
    }

    public Optional<PFProductSubItem> fetchPfProductSubItem(String productCd, Integer stage, Integer cycleInterval, String cycleType) {
        return Optional.ofNullable(assetAccountClient.querySubProduct(productCd, stage, cycleInterval, cycleType));
//        return productConfigClient.productSubConf().values().stream()
//                .filter(item -> StringUtils.equals(item.getProductCd(), productCd))
//                .filter(item -> stage.equals(item.getCycleCnt()))
//                .filter(item -> "Y".equals(item.getStatus()))
//                .findAny();
    }
}
