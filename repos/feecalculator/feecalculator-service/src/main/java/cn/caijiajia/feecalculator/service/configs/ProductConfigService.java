package cn.caijiajia.feecalculator.service.configs;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.service.GrayUtilService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.cls.param.def.*;
import cn.sunline.cls.param.enums.OmnibusFeeType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author yinjiaqi
 * @Date 2020/5/14 16:56
 */
@Service
@Slf4j
public class ProductConfigService {

    private static final String PRODUCT_CONFIG_JOINER = "|";

    @Autowired
    private UnifiedParameterFacility facility;
    @Autowired
    private GrayUtilService grayUtilService;

    private static String buildProductConfigKey(String productCd, String productSubCd) {
        return String.join(PRODUCT_CONFIG_JOINER, productCd, productSubCd);
    }

    /**
     * 查产品组信息
     *
     * @param productGroupCd
     * @return
     */
    public ProductGroup mapProductGroupByCode(String productGroupCd) {
        ProductGroup productGroup = facility.retrieveParameterObject(productGroupCd, ProductGroup.class);
        if (Objects.isNull(productGroup)) {
            throw new CjjServerException(ErrorCode.NO_PRODUCT.getCode(), ErrorCode.NO_PRODUCT.getValue());
        }
        if (grayUtilService.isGray(productGroupCd,  GrayUtilService.PRODUCT_MESSAGE)) {
            log.info("productGroupCd:{},ProductGroup:{}", productGroupCd, JSONObject.toJSONString(productGroup));
        }
        return productGroup;
    }

    /**
     * APR模式相关配置查询
     *
     * @param productSubCd
     * @param omnibusFeeType
     * @return
     */
    public OmnibusFeeDetails retrieveOmnibusFeeDetails(String productCd, String productSubCd, OmnibusFeeType omnibusFeeType) {
        String key = buildProductConfigKey(productCd, productSubCd);
        return facility.retrieveOmnibusFeeDetails(key, omnibusFeeType);
    }

    /**
     * 查产品信息
     *
     * @param productCd
     * @return
     */
    public Product mapProductByCode(String productCd) {
        Product product = facility.retrieveParameterObject(productCd, Product.class);
        if (Objects.isNull(product)) {
            throw new CjjServerException(ErrorCode.NO_PRODUCT.getCode(), ErrorCode.NO_PRODUCT.getValue());
        }
        if (grayUtilService.isGray(productCd,  GrayUtilService.PRODUCT_MESSAGE)) {
            log.info("productCd:{},Product:{}", productCd, JSONObject.toJSONString(product));
        }
        return product;
    }

    /**
     * 查子产品信息
     *
     * @param productCd
     * @param productSubCd
     * @return
     */
    public ProductSub mapProductSubByCode(String productCd,String productSubCd) {
        String key = buildProductConfigKey(productCd, productSubCd);
        ProductSub productSub = facility.retrieveParameterObject(key, ProductSub.class);
        if (Objects.isNull(productSub)) {
            throw new CjjServerException(ErrorCode.NO_SUB_PRODUCT.getCode(), ErrorCode.NO_SUB_PRODUCT.getValue());
        }
        if (grayUtilService.isGray(productCd,  GrayUtilService.PRODUCT_MESSAGE)) {
            log.info("productCd:{},productSubCd:{},ProductSub:{}", productCd, productSubCd, JSONObject.toJSONString(productSub));
        }
        return productSub;
    }

    /**
     * 查询冲销顺序
     * @param key
     * @return
     */
    public HierarchyTable getHierarchyTable(String key){
        return facility.retrieveParameterObject(key, HierarchyTable.class);
    }

}
