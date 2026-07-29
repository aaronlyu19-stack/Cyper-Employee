package cn.caijiajia.customercenter.customer.bo;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 地址解析对象
 *
 * @author 黄士民
 * @date 2024/5/14 10:54
 */
@Data
public class CustomerAddressParserConfig {

    private String addressPattern;

    private boolean saveOldVersionResult;

    private String cacheRefreshDuration = "5m";

    private Integer cacheRefreshOffsetSeconds = 60;

    private Map<String, String> networkProxyAddressPrefixRules = new HashMap<>();

    private Map<String, String> locationAddressMappingRules = new HashMap<>();

}
