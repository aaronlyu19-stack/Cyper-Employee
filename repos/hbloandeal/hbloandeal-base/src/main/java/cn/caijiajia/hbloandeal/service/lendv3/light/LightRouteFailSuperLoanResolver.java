package cn.caijiajia.hbloandeal.service.lendv3.light;

import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.LightRouteFailSuperLoanConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import com.alibaba.excel.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 轻资产路由无资方时的贷超导流Resolver。
 * <p>
 * 在Resolver链中位于 LendMatchCheckResolver 之前执行：
 * - loanAllow != 0 → return null（放行，继续链）
 * - loanAllow == 0 且 confplus 开关开启 → 构建 TOAST_TOOLTIP 响应，跳转贷超H5
 * - loanAllow == 0 但 开关关闭/配置缺失 → return null（降级，交给 LendMatchCheckResolver 走原有弹框逻辑）
 *
 * @author huanghao
 * @date 2026/03/23
 */
@Slf4j
@Service
public class LightRouteFailSuperLoanResolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {

    private static final int RESP_CODE_SUCCESS = 200;
    private static final String LOAN_ALLOW_REJECTED = "0";
    private static final String DEFAULT_DISMISS_SELF = "true";
    private static final String TRY_LEND_DEFAULT_INTERCEPT_CODE = "65000";

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req req) {
        // 1. 从缓存获取路由结果
        LendMatchV2Resp lendMatchV2Resp = lendV2CacheService.queryLendMatchV2(req.getLoanLifeToken());
        if (lendMatchV2Resp.getRespCode() != RESP_CODE_SUCCESS || lendMatchV2Resp.getLightLendInfo() == null) {
            return null;
        }

        // 2. 非 loanAllow=0 场景，放行
        String loanAllow = lendMatchV2Resp.getLightLendInfo().getLoanAllow();
        if (!LOAN_ALLOW_REJECTED.equals(loanAllow)) {
            return null;
        }

        // 3. loanAllow=0，判断confplus贷超导流开关
        LightRouteFailSuperLoanConfig superLoanConfig = configs.getLightRouteFailSuperLoan();
        if (superLoanConfig == null || !superLoanConfig.isEnabled()) {
            return null;
        }

        // 4. 开关开启，构建 TOAST_TOOLTIP 响应
        log.info("轻资产路由无资方，走贷超导流新路径, loanLifeToken={}", req.getLoanLifeToken());
        return hbloandealLoanMapService.lightLendRouteFailedQuit(() -> buildSuperLoanResp(superLoanConfig, lendMatchV2Resp));
    }

    /**
     * 构建贷超导流的 TOAST_TOOLTIP 响应，同时落前置流水埋点。
     */
    private TryLendV2Resp buildSuperLoanResp(LightRouteFailSuperLoanConfig config, LendMatchV2Resp lendMatchV2Resp) {
        String reasonCode = recordRouteFailMetrics(lendMatchV2Resp);

        ToastInfo toastInfo = ToastInfo.builder()
                .force(true)
                .dismissSelf(Boolean.parseBoolean(
                        Optional.ofNullable(config.getToastDismissSelf()).orElse(DEFAULT_DISMISS_SELF)))
                .message(config.getRedirectTipText())
                .url(config.getSuperLoanPageUrl())
                .trackName(config.getTrackName())
                .build();

        TryLendV2Resp resp = TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_TOAST_TOOLTIP)
                .toastInfo(toastInfo)
                .build();
        resp.setReasonCode(reasonCode);
        resp.setReasonDesc(lendMatchV2Resp.getLightLendInfo().getLoanMsg());
        return resp;
    }

    /**
     * 落前置流水 ReasonCode/ReasonDesc 并发送埋点，返回最终使用的 reasonCode。
     * 镜像 LendMatchCheckResolver.buildLightInterceptRespV4 的落记逻辑，保证新路径不丢埋点。
     */
    private String recordRouteFailMetrics(LendMatchV2Resp lendMatchV2Resp) {
        LendPrepositionRecord record = recordService.queryRecord();
        record.setReasonDesc(lendMatchV2Resp.getLightLendInfo().getLoanMsg());
        String reasonCode = TRY_LEND_DEFAULT_INTERCEPT_CODE;
        if (StringUtils.isBlank(record.getReasonCode()) && Objects.nonNull(lendMatchV2Resp.getLightLendInfo().getLoanCode())) {
            reasonCode = String.valueOf(lendMatchV2Resp.getLightLendInfo().getLoanCode());
            record.setReasonCode(reasonCode);
        }
        recordService.sendMetricsLogger(record);
        return reasonCode;
    }
}
