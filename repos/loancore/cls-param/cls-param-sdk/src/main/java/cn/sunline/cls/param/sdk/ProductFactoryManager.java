package cn.sunline.cls.param.sdk;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/05/13 13:52
 */
@Component
public class ProductFactoryManager {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;
    /**
     * 根据产品代码加载产品
     * @param productGroupCd
     * @return
     */
    public ProductGroup loadProductGroup(String productGroupCd){
        if (logger.isDebugEnabled()){
            logger.debug("获取产品组[{}]", productGroupCd);
        }
        ProductGroup productGroup = unifiedParameterFacility.retrieveParameterObject(productGroupCd, ProductGroup.class);
        if(productGroup == null){
            RespCode.E_003.exception("参数异常，产品组:[" + productGroup + "]不存在");
        }
        return productGroup;
    }
    /**
     * 根据产品代码加载产品组
     * @param productCd
     * @return
     */
    public ProductGroup loadProductGroupByProductCd(String productCd){
        if (logger.isDebugEnabled()){
            logger.debug("获取产品[{}]", productCd);
        }
        Product product = unifiedParameterFacility.retrieveParameterObject(productCd, Product.class);
        if(product == null){
            RespCode.E_003.exception("参数异常，产品代码:[" + productCd + "]不存在");
        }


        return loadProductGroup(product.productGroupCd);
    }

    /**
     * 根据产品代码加载产品
     * @param productCd
     * @return
     */
    public Product loadProduct(String productCd){
        if (logger.isDebugEnabled()){
            logger.debug("获取产品[{}]", productCd);
        }
        Product product = unifiedParameterFacility.retrieveParameterObject(productCd, Product.class);
        if(product == null){
            RespCode.E_003.exception("参数异常，产品代码:[" + productCd + "]不存在");
        }
        return product;
    }

    /**
     * 是否账单制
     * @param productGroup
     * @return
     */
    public boolean isBilling(ProductGroup productGroup){
        if(ProductGroupType.Z.equals(productGroup.productGroupType)){
            return true;
        }
        return false;
    }

    public boolean isBillingByProductCd(String productCd){
        ProductGroup productGroup = loadProductGroupByProductCd(productCd);
        return isBilling(productGroup);
    }

    public boolean isBillingByProductGroupCd(String productGroupCd){
        ProductGroup productGroup = loadProductGroup(productGroupCd);
        return isBilling(productGroup);
    }

}

