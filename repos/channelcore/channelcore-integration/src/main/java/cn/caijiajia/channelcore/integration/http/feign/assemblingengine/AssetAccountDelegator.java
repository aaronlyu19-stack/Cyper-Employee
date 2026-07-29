package cn.caijiajia.channelcore.integration.http.feign.assemblingengine;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.assemblingengine.configclient.client.ProductConfigClient;
import cn.caijiajia.channelcore.integration.http.feign.BaseDelegator;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用产品工厂相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Component("channelAssetAccountDelegator")
public class AssetAccountDelegator extends BaseDelegator {

    @Autowired
    private AssetAccountClient assetAccountClient;
    @Autowired
    private ProductConfigClient productConfigClient;

    /**
     * 查询businessType下所有产品
     *
     * @param businessType
     * @return
     */
    public List<PFProductItem> queryProduct(String businessType) {
        return assetAccountClient.queryProductCd(businessType);
    }

    /**
     * 查询businessType下所有子产品
     *
     * @param businessType
     * @return
     */
    public List<PFProductSubItem> queryProductSub(String businessType) {
        List<PFProductItem> pfProductItems = this.queryProduct(businessType);
        if (CollectionUtils.isEmpty(pfProductItems)) {
            return Lists.newArrayList();
        }
        List<String> productCds = pfProductItems.stream().map(PFProductItem::getProductCd).distinct().collect(Collectors.toList());
        Map<String, PFProductSubItem> pfProductSubItemMap = this.productConfigClient.productSubConf();
        if (!MapUtils.isEmpty(pfProductSubItemMap)) {
            return pfProductSubItemMap.values().stream()
                    .filter(pfProductSubItem -> productCds.contains(pfProductSubItem.getProductCd()))
                    .collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }


}
