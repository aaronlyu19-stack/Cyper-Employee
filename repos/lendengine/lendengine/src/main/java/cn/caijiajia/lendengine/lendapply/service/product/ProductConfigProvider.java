package cn.caijiajia.lendengine.lendapply.service.product;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.product.client.ProductConfigProxyClient;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 产品工厂代理客户端
 *
 * @author liMingLiang
 */
@Component
public class ProductConfigProvider {

    private static final String FIELD_PRODUCT_CD = "productCd";
    private static final String FIELD_STAGE = "stage";
    @Autowired
    private ProductConfigProxyClient productConfigClient;

    /**
     * 获取账户类型，APT_ASSET场景不可用
     */
    public String safetyAccountType(String productCd) {
        return fetchAccountType(productCd).orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.FETCH_ACCOUNT_TYPE_ERROR, productCd));
    }

    /**
     * 获取账户类型，APT_ASSET场景不可用
     */
    private Optional<String> fetchAccountType(String productCd) {
        Args.notNull(productCd, FIELD_PRODUCT_CD);

        return pfProductByProductCd(productCd).map(PFProductItem::getQuotaAccount);
    }

    public Optional<PFProductItem> pfProductByProductCd(String productCd) {
        Args.notNull(productCd, FIELD_PRODUCT_CD);

        return productConfigClient.fetchPfProductByProductCd(productCd);
    }

    public Optional<PFProductSubItem> pfProductSubItem(String productCd, Integer stage, Integer cycleInterval, String cycleType) {
        Args.notNull(productCd, FIELD_PRODUCT_CD);
        Args.notNull(stage, FIELD_STAGE);

        return productConfigClient.fetchPfProductSubItem(productCd, stage, cycleInterval, cycleType);
    }
}
