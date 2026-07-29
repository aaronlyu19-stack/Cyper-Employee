package cn.caijiajia.lendengine.lendcommonservice.util;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.configclient.client.ProductConfigClient;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.loanutil.enums.ProductEnum;
import com.google.common.base.Strings;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ProductConfigService {

    @Autowired
    private ProductConfigClient productConfigClient;

    @Autowired
    private ProductConfigService productConfigProxyService;

    // 没有product的productCd
    private static List<String> NO_PRODUCT_TYPES =  new ArrayList<>();

    // product为ANY_REPAY 的productCd
    private static List<String> PRODUCT_ANY_REPAY =  new ArrayList<>();

    private static String ANY_REPAY = "ANY_REPAY";

    public static List<String> NEW_PRODUCTID_CONFIG = new ArrayList<>
            (Arrays.asList(ProductEnum.DS_BALANCE_TRANSFER.name(),ProductEnum.DS_CASH.name(),ProductEnum.DS_HUGE_LOAN.name()));

    static {
        NO_PRODUCT_TYPES.add("BALANCE_TRANSFER");
        NO_PRODUCT_TYPES.add("CASH");

        PRODUCT_ANY_REPAY.add("BALANCE_TRANSFER_ANY_REPAY");
        PRODUCT_ANY_REPAY.add("CASH_ANY_REPAY");


    }

    /**
     * 获取账户类型
     */
    public String getAccountTypeByProductCd(String productCd) {
        return fetchAccountType(productCd).orElse(null);
    }

    /**
     * 获取账户类型
     */
    private Optional<String> fetchAccountType(String productCd) {
        return fetchPFProductByProductCd(productCd).map(PFProductItem::getQuotaAccount);
    }

    public Optional<PFProductItem> fetchPFProductByProductCd(String productCd) {
        Map<String, PFProductItem> map = productConfigClient.productConf();
        return Optional.ofNullable(map.get(productCd));
    }

    public String getProductByProductCd(String productCd) {
        if (Strings.isNullOrEmpty(productCd) || NO_PRODUCT_TYPES.contains(productCd)) {
            return null;
        }

        if (PRODUCT_ANY_REPAY.contains(productCd)) {
            return ANY_REPAY;
        }

        return productCd;
    }

    public String getTagByProductCd(String productCd, String bizTypeTag) {
        if (!Strings.isNullOrEmpty(productCd) && PRODUCT_ANY_REPAY.contains(productCd) && StringUtils.isBlank(bizTypeTag)) {
            return "REPAY_ANY";
        }
        return bizTypeTag;
    }

    public String getBizTypeByProductCd(String productCd) {
        String accountType = productConfigProxyService.getAccountTypeByProductCd(productCd);
        if ("API_ASSET_SELF".equals(productCd)) {
            return "API_ASSET";
        }

        return accountType;
    }
}
