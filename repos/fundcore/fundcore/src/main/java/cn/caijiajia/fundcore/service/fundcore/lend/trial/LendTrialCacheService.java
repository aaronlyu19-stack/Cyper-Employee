package cn.caijiajia.fundcore.service.fundcore.lend.trial;

import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款试算结果缓存读取服务
 * 对应写入位置：{@link cn.caijiajia.fundcore.service.fundcore.lend.trial.impl.CommonLendTrialService}
 * 缓存 key 模板：{@link ContractConstant#LEND_TRIAL_CACHE_TEMPLATE}
 *
 * 注意：本服务只做纯读，不判断 configs.getLendTrialNoRequiredBanks 白名单——
 * 白名单是调用方的业务前置条件，应由调用方自行判断。
 */
@Slf4j
@Service
public class LendTrialCacheService {

    @Autowired
    private RedisSerivce redisSerivce;

    /**
     * 读取缓存里的完整 LendTrialResult，缓存不存在或解析失败返回 null
     */
    public LendTrialResult getCachedTrialResult(String bank, String uid) {
        String cached = redisSerivce.get(String.format(ContractConstant.LEND_TRIAL_CACHE_TEMPLATE, bank, uid));
        if (StringUtils.isBlank(cached)) {
            return null;
        }
        try {
            Object parse = JSON.parse(cached);
            return JSONObject.parseObject(parse.toString(), LendTrialResult.class);
        } catch (Exception e) {
            log.warn("解析 LendTrialResult 缓存失败, bank={}, uid={}", bank, uid, e);
            return null;
        }
    }

    /**
     * 只取 loanTrialNo（最常见场景），缓存缺失或字段为空返回 null
     *
     * @param bank 银行
     * @param uid 用户ID
     * @return {@link String }
     */
    public String getCachedLoanTrialNo(String bank, String uid) {
        LendTrialResult result = getCachedTrialResult(bank, uid);
        return result == null ? null : result.getLoanTrialNo();
    }
}
