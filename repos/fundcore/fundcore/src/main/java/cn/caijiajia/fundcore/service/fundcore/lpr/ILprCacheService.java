package cn.caijiajia.fundcore.service.fundcore.lpr;

import java.util.Date;
import java.util.Map;

/**
 * Lpr缓存利率
 *
 * @Author wangjingyuan
 * @Date 2019-12-19 11:24
 * @Version 1.0
 **/
public interface ILprCacheService {

    /**
     * 获取LPR信息
     *
     * @param bank
     * @param params
     * @return
     */
    String getLpr(String bank, Map<String, Object> params);

    /**
     * 查询利率有效日期
     *
     * @param bank
     * @param params
     * @return
     */
    Date getLprEffDate(String bank, Map<String, Object> params);
}
