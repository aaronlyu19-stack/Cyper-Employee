package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.ProductSubCdInfoGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.ProductSubCdInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 获取ProductSubCd，其中包含ProductCd和ProductGroupCd的所有所需信息
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherProductSubCdImpl implements IBizCacheService<ProductSubCdInfoGatherReq, ProductSubCdInfo> {

    @Autowired
    protected ProductConfigProvider productConfigProvider;

    @Override
    public ProductSubCdInfo fetch(ProductSubCdInfoGatherReq productSubCdInfoGatherReq) {
        Optional<PFProductItem> productItemOptional = productConfigProvider.pfProductByProductCd(productSubCdInfoGatherReq.getProductCd());
        Optional<PFProductSubItem> pfProductSubItemOptional = productConfigProvider.pfProductSubItem(productSubCdInfoGatherReq.getProductCd(),
                productSubCdInfoGatherReq.getStage(), productSubCdInfoGatherReq.getCycleInterval(), productSubCdInfoGatherReq.getCycleType());
        if (!productItemOptional.isPresent() || !pfProductSubItemOptional.isPresent()) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PRODUCT_CONFIG_NOT_FOUND,
                    productSubCdInfoGatherReq.getProductCd() + " - " + productSubCdInfoGatherReq.getStage());
        }
        PFProductItem pfProductItem = productItemOptional.get();
        PFProductSubItem pfProductSubItem = pfProductSubItemOptional.get();
        return ProductSubCdInfo.builder()
                .productCd(pfProductItem.getProductCd())
                .productGroupCd(pfProductItem.getProductGroupCd())
                .productSubCd(pfProductSubItem.getProductSubCd())
                .accountType(pfProductItem.getQuotaAccount())
                .repayMethod(pfProductSubItem.getRepayMethod())
                .minAmt(pfProductSubItem.getMinAmt())
                .build();
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.PRODUCT_SUB_CD;
    }
}
