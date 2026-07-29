package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.resolver.input;

import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.api.IBizDecisionCommonLendRouteInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.dto.BizDecisionCommonLendRouteReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.trial.adapter.LendRouteTrialAdaptor;
import cn.caijiajia.redis.client.RedisClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BizDecisionBankRouteInputActualAnnualFeeRateResolver implements IBizDecisionCommonLendRouteInputResolver {

    @Autowired
    private LendRouteTrialAdaptor lendRouteTrialAdaptor;

    @Autowired
    private LendPropertyValidator validator;

    @Resource(name = "lendengineRedisClient")
    private RedisClient redisClient;

    /**
     * Redis缓存key格式：le:preRouteResult:{uid}:{bizSerial}
     */
    private static final String KEY_FORMAT = "le:preRouteResult:%s:%s";

    @Override
    public String resolve(BizDecisionCommonLendRouteReq req) {
        if (req.getLendRouteWay() == LendRouteWayEnum.OUT_AD) {
            return null;
        }
        if (StringUtils.isNotBlank(req.getActualAnnualFeeRate())) {
            return req.getActualAnnualFeeRate();
        }
        validator.validate(req);
        // 获取上次路由的资金包和资方
        String bankAssetIdStr = redisClient.get(String.format(KEY_FORMAT, req.getUid(), req.getBizSerial()));
        if (StringUtils.isBlank(bankAssetIdStr) || !StringUtils.contains(bankAssetIdStr, "-")) {
            return lendRouteTrialAdaptor.trialForActualAnnualFeeRate(req, null,null);
        }
        String[] bankAssetId = bankAssetIdStr.split("-");
        return lendRouteTrialAdaptor.trialForActualAnnualFeeRate(req, bankAssetId[0], bankAssetId[1]);

    }

    @Override
    public BizDecisionBankRouteElementEnum elementProvided() {
        return BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE;
    }

    /**
     * 保存重资产路由结果到Redis缓存
     * <p>
     * 该方法用于在重资产路由成功后，将路由结果（资金方和资金包信息）缓存到Redis中。
     * 缓存的目的是为了在下次路由时可以基于上次路由结果进行试算，提供更准确的年化费率。
     *
     * <p>使用场景：
     * <ul>
     *     <li>在路由流程成功后调用，记录本次路由选择的资金方和资金包</li>
     *     <li>下次路由时通过 {@link #resolve(BizDecisionCommonLendRouteReq)} 方法读取缓存数据</li>
     *     <li>基于缓存的路由结果调用试算接口，获取更精确的实际年化费率</li>
     * </ul>
     *
     * <p>缓存策略：
     * <ul>
     *     <li>缓存key格式：le:preRouteResult:{uid}:{bizSerial}</li>
     *     <li>缓存value格式：{bank}-{assetId}</li>
     *     <li>缓存有效期：30分钟</li>
     * </ul>
     *
     * <p>异常处理：
     * 采用静默失败策略，任何异常都不会影响主流程。即使缓存失败，下次路由仍可正常进行，
     * 只是可能无法基于上次路由结果进行试算。
     *
     * @param uid           用户uid，不能为空
     * @param bizSerial     业务流水号，不能为空
     * @param bank          资金方代码，不能为空
     * @param assetId       资金包ID，不能为空
     */
    public void saveLendRouteResult(String uid, String bizSerial, String bank, String assetId) {
        try {
            // 参数校验：任一参数为空则直接返回，不进行缓存
            if (StringUtils.isBlank(uid) || StringUtils.isBlank(bizSerial)
                    || StringUtils.isBlank(bank) || StringUtils.isBlank(assetId)) {
                log.warn("saveLendRouteResult参数不完整，跳过缓存保存. uid={}, bizSerial={}, bank={}, assetId={}",
                        uid, bizSerial, bank, assetId);
                return;
            }

            // 构建缓存key：le:preRouteResult:{uid}:{bizSerial}
            String key = String.format(KEY_FORMAT, uid, bizSerial);

            // 构建缓存value：{bank}-{assetId}
            String value = bank + "-" + assetId;

            // 保存到Redis，设置30分钟过期时间
            ValueOperations<String, String> ops = redisClient.getRedisOps().opsForValue();
            ops.set(key, value, 30, TimeUnit.MINUTES);

        } catch (Exception e) {
            // 静默失败：缓存保存失败不影响主流程，仅记录日志
            LELog.warn(log, e, () -> LogPayLoad.of("保存路由结果到缓存失败", uid, bizSerial));
        }
    }

}
