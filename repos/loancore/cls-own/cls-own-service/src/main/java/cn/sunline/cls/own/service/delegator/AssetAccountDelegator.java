package cn.sunline.cls.own.service.delegator;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.sunline.cls.param.enums.ProductGroupType;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 资产账户相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/10/28
 */
@Component
public class AssetAccountDelegator {

    public Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private ProductMappingService productMappingService;
    @Autowired
    private AssetAccountClient assetAccountClient;

    /**
     * 根据业务类型查询产品组
     * 根据businessType查询产品工厂的配置
     * 如果产品是订单制,还需要兼容productconfig的配置
     *
     * @param businessType
     * @return
     */
    public List<String> queryProductGroupCd(String businessType) {
        List<String> productGroupCds = Lists.newArrayList();
        try {
            PFProductGroupItem pfProductGroupItem = assetAccountClient.queryProductGroupCd(businessType);
            Optional.ofNullable(pfProductGroupItem).ifPresent(productGroupItem -> {
                if (ProductGroupType.D.name().equals(productGroupItem.getProductGroupType())){
                    try {
                        Optional.ofNullable(productGroupItem.getProductGroupCd()).filter(StringUtils::isNotBlank).ifPresent(productGroupCds::add);
                        Optional<ProductGroupMapping> productGroupMappingOptional = Optional.ofNullable(productMappingService.mapProductGroup(businessType));
                        productGroupMappingOptional.ifPresent(productGroupMapping -> productGroupCds.add(productGroupMapping.getProductGroup()));
                    } catch (Exception e) {
                        logger.warn(String.format("fetch ProductConfig error by %s", businessType), e);
                        productGroupCds.clear();
                    }
                }
            });
        } catch (Exception e) {
            logger.warn(String.format("fetch ProductConfig error by assetAccount %s", businessType), e);
            productGroupCds.clear();
        }
        return productGroupCds;
    }
}
