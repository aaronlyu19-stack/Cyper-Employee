package cn.caijiajia.lendengine.service.impl.lend;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.DarkPeriodModule;
import cn.caijiajia.jasmine.RateLimiterClient;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.ILimitService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import cn.caijiajia.sequence.common.req.RateLimiterReq;
import cn.caijiajia.sequence.common.resp.JasmineApiResp;
import cn.caijiajia.sequence.feignclient.RateLimiterFeignApiClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author handian
 * @Date 2022/2/28 15:28
 * @Description:
 */
@Service
@Slf4j
public class LimitServiceImpl implements ILimitService {

    final static String BASE_LIMIT_KEY = "lendengineLendBucketByAssetId-";
    final static String SPLIT = "-";


    @Autowired
    private RateLimiterFeignApiClient rateLimiterFeignApiClient;

    @Autowired
    private RateLimiterClient rateLimiterClient;

    @Autowired
    private Configs configs;

    @Autowired
    private FundConfigService fundConfigService;

    /**
     * 新增or更新限流配置 并获取
     *
     * @param lendApplyBo
     * @return
     */
    @Override
    public boolean saveOrUpdateRateLimiterAndAcquire(LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LELog.debug(log, (() -> LogPayLoad.of("lendRecordDataBo is", lendRecordDataBo)));
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
        Integer limitRate = Optional.ofNullable(lendConfig)
                .map(FundConfigLendConfig::getDarkPeriodModule)
                .map(DarkPeriodModule::getLimitingRate)
                .orElse(null);
        if (limitRate == null) {
            LELog.info(log, () -> LogPayLoadInvoke.of("未获取到指定限流配置,不限流", lendRecordDataBo, limitRate));
            return Boolean.TRUE;
        }
        String limitKey = StringUtils.join(BASE_LIMIT_KEY, lendRecordDataBo.getAssetId());
        JasmineApiResp jasmineApiResp = rateLimiterFeignApiClient.saveOrUpdateRateLimiter(RateLimiterReq.builder()
                .name(limitKey)
                .context(LEConstants.SYSTEM)
                .maxPermits(limitRate)
                .rate(Double.valueOf(limitRate))
                .build());
        if (jasmineApiResp == null || !jasmineApiResp.isResult()) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.LIMIT_RATER_CREATE_ERROR);
        }
        return rateLimiterClient.acquire(limitKey);
    }


}
