package cn.caijiajia.fundcore.bo.trans;

import java.util.Map;

/**
 * 黑暗期配置检查BO
 *
 * @Author wangjingyuan
 * @Date 2019-09-23 11:12
 * @Version 1.0
 **/
public interface IDarkCheckTransBo extends IBankBizSupport {
    
    String assetId = null;

    /**
     * 获取资金包
     * @return
     */
    default String getAssetId() {
        return null;
    }

    /**
     * 黑暗期扩展参数
     * @return
     */
    default Map<String, Object> getDarkCheckExtInfoMap() {
        return null;
    }
    
}
