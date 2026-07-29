package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.riskbizcore.common.resp.LiReasonCodeResp;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 老核心借款订单相关信息适配服务
 *
 * @author liMingLiang
 */
@Slf4j
@Service
public class BizCacheGatherLendAuditExtendInfoImpl implements IBizCacheService<String, Map<String, Object>> {

    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @Override
    public Map<String, Object> fetch(String orderNo) {
        try {
            LiReasonCodeResp lastLiReasonCode = riskbizcoreFeignClient.getLastLiReasonCode(orderNo);
            String extendInfo = lastLiReasonCode.getExtendInfo();
            if (StringUtils.isNotBlank(extendInfo)) {
                return JSONObject.parseObject(extendInfo, Map.class);
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("获取贷中审核输出信息异常", orderNo));
        }
        return new HashMap<>(0);
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.LEND_AUDIT_EXTEND_INFO;
    }
}
