package cn.caijiajia.channelcoreapi.integration.creditcore;

import java.util.Map;

import cn.caijiajia.channelcoreapi.constants.creditcore.CreditName;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditDataCollectBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditPushBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * <pre>
 * 调用CreditCore应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface ICreditCoreDelegator extends IDelegator {

    /**
     * 资信获取经纬度
     *
     * @param channel     渠道
     * @param uid         内部用户id
     * @param lbsCreditBO lbs业务对象
     * @return LbsCreditBO
     */
    LbsCreditBO lbsCollect(String channel, String uid, LbsCreditBO lbsCreditBO);
    
    /**
     * <strong>资信数据保持<strong>
     * 
     * @param channel 渠道
     * @param uid 用户UID
     * @param dataMap dataMap
     * @param dataId dataId
     * @param creditName 资信
     * @return CreditPushBO
     */
    CreditPushBO pushData (String channel, String uid, Map<String,Object> dataMap, String dataId, CreditName creditName);
    
    /**
     * <strong>身份证OCR<strong>
     * 
     * @param channel 渠道
     * @param uid 用户UID
     * @param imgBase64 身份证Base64
     * @param supplier 供应商
     * @param tokenId 资信TK
     * @param creditName 资信
     * @return CreditDataCollectBO
     */
    CreditDataCollectBO dataCollectIDnoOCR(String channel, 
            String uid, String imgBase64, String supplier, String tokenId, CreditName creditName);
}
