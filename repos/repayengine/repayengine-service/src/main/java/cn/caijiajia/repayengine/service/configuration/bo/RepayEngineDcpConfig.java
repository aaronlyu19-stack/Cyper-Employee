package cn.caijiajia.repayengine.service.configuration.bo;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @author liMingLiang
 * @date 2020/11/3
 */
@Data
public class RepayEngineDcpConfig {

    /**
     * 资方包含在列表中时，强制走指定流程
     */
    private Set<String> bankAssetIdSet;

    /**
     * uid前缀在列表中时，强制走指定流程
     */
    private List<String> uidPrefixList;

    /**
     * 指定流程
     */
    private String grayVersion;
}
