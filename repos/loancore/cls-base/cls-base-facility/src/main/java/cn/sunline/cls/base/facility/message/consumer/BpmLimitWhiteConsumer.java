package cn.sunline.cls.base.facility.message.consumer;

import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.manager.CustManager;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 监控riskaccountengine额度白名单审批消息
 *
 * @author wangtaotao
 */
@Slf4j
@Component
public class BpmLimitWhiteConsumer {
    /**
     * 分布式锁前缀
     */
    private static final String LOCK_KEY = "LIMIT_WHITE_LIST_";

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private CustManager custManager;

    /**
     * 处理工单审批的额度白名单消息
     *
     * @param bpmLimitWhiteListMsg 额度白名单审批消息
     */
    public void dealLimitWhiteList(@Payload BpmLimitWhiteListMsg bpmLimitWhiteListMsg) {
        String msg = String.format("bpmLimitWhiteListMsg：%s", JSON.toJSONString(bpmLimitWhiteListMsg));
        log.info(msg);
        if (BpmLimitApproveConstant.STATUS_APPROVED.name().equals(bpmLimitWhiteListMsg.getStatus())) {
            Map<String, String> dataMap = bpmLimitWhiteListMsg.getDataMap();
            // 消息体校验
            if (StringUtils.isEmpty(bpmLimitWhiteListMsg.getOrderNo()) ||
                    MapUtils.isEmpty(dataMap) ||
                    CollectionUtils.isEmpty(bpmLimitWhiteListMsg.getZdata()) ||
                    CollectionUtils.isEmpty(bpmLimitWhiteListMsg.getZdata().get(0).get(BpmLimitApproveConstant.BO_EU_OS_EDBMD_ZHXX.name()))) {
                log.warn("bpmLimitWhiteListMsg error by param empty");
                return;
            }
            String lockKey = LOCK_KEY + bpmLimitWhiteListMsg.getOrderNo();
            try {
                distributedLock.lock(lockKey);
                // 构建消息对象
                List<Map<String, String>> dataList = bpmLimitWhiteListMsg.getZdata().get(0).get(BpmLimitApproveConstant.BO_EU_OS_EDBMD_ZHXX.name());
                List<LimitWhiteListMsgBo> limitWhiteListMsgBos = dataList.stream()
                        .map(e -> LimitWhiteListMsgBo.builder()
                                .startName(bpmLimitWhiteListMsg.getStartName())
                                .uid(e.get(BpmLimitApproveConstant.YHUID.name()))
                                .limit(Integer.valueOf(e.get(BpmLimitApproveConstant.DYZHED.name())))
                                .businessType(e.get(BpmLimitApproveConstant.ZHJE.name()))
                                .operation(dataMap.get(BpmLimitApproveConstant.CZLX.name()))
                                .sceneType(dataMap.get(BpmLimitApproveConstant.CJLX.name()))
                                .reason(dataMap.get(BpmLimitApproveConstant.CEYY.name()))
                                .build()).collect(Collectors.toList());
                custManager.saveClsAccountLimitWhite(limitWhiteListMsgBos);
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
    }
}
