package cn.caijiajia.lendengine.lendcommonservice.service.cache;

import cn.caijiajia.lendengine.common.preloan.PreLoanExtendParam;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 业务缓存实现类
 *
 * @author: 郭永康
 * @date 2024-04-16 10:48
 **/
@Slf4j
@Service
public class BizCacheService {

    private static final String PRE_LEND_CJJ_ID = "preLendCjjId";

    private static final String PRE_LEND_EXTEND_KEY = "preLendExtend";

    @Autowired
    private NewCacheService cacheService;

    /**
     * 将用户的预借款流程中涉及到的cjjId缓存起来。
     * 这样做是为了在一定时间内提高获取该信息的效率，避免频繁的数据库查询或外部调用。
     *
     * @param uid   用户的唯一标识符，用于区分不同的用户。
     * @param cjjId 需要缓存的cjjId，具体含义根据上下文确定。
     */
    public void cachePreLendCjjId(String uid, String cjjId) {
        // 使用缓存服务将用户的cjjId缓存起来，缓存时间为3天
        cacheService.set(PRE_LEND_CJJ_ID + uid, cjjId, 3, TimeUnit.DAYS);
    }


    /**
     * 获取预借款流程中缓存的cjjId
     *
     * @param uid 用户的唯一标识符，用于查询特定用户的缓存数据。
     * @return 返回以uid为键的缓存中存储的cjjId字符串。如果缓存中不存在该数据，则返回null或空字符串。
     */
    public String queryPreLendCjjId(String uid) {
        return cacheService.get(PRE_LEND_CJJ_ID + uid);
    }

    /**
     * 缓存预借款扩展信息
     *
     * @param loanLifeToken    借阅生命周期的令牌，用于唯一标识一个借阅请求。
     * @param result           扩展信息的结果，通常包含借阅请求的处理状态或相关反馈信息。
     * @param preLoanExpireDay 审核时效时间
     */
    public void cachePendingLendRequestExtend(String loanLifeToken, String result, Integer preLoanExpireDay) {
        // 使用缓存服务将借阅请求的扩展信息存储起来，设定缓存的有效期为3天
        cacheService.set(PRE_LEND_EXTEND_KEY + loanLifeToken, result, preLoanExpireDay, TimeUnit.DAYS);
    }

    /**
     * 清理预借款扩展信息
     *
     * @param loanLifeTokens    借阅生命周期的令牌集合，用于唯一标识一个借阅请求
     */
    public void deletePendingLendRequestExtend(List<String> loanLifeTokens) {
        if (CollectionUtils.isEmpty(loanLifeTokens)){
            return;
        }
        cacheService.delete(loanLifeTokens.stream().map(loanLifeToken -> PRE_LEND_EXTEND_KEY + loanLifeToken).toArray(String[]::new));
    }
    

    /**
     * 获取预借款扩展信息
     *
     * @param loanLifeToken 借款生命周期的令牌，用于唯一标识一个借款请求
     * @return 返回一个包含借款请求扩展信息的Map对象，如果无法查询到相关信息或发生异常，则返回null
     */
    public PreLoanExtendParam queryPendingLendRequestExtend(String loanLifeToken) {
        try {
            // 从缓存中获取指定借款请求的扩展信息
            String result = cacheService.get(PRE_LEND_EXTEND_KEY + loanLifeToken);
            if (StringUtils.isNotEmpty(result)) {
                // 如果获取到结果，将其解析为Map对象并返回
                return JSON.parseObject(result, PreLoanExtendParam.class);
            }
        } catch (Exception e) {
            log.error("获取预借款扩展信息异常: loanLifeToken-{}", loanLifeToken, e);
            return null;
        }
        return null;
    }

}
