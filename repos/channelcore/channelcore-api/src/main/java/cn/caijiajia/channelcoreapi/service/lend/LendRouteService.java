package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LeLendRouteResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendRouteBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendRouteInfoBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.LendTrialRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendTrialRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 借款路由
 *
 * @author liuchenglong
 * @date 2025-02-18 19:55
 */
@Slf4j
@Service("apiLendRouteService")
public class LendRouteService {

    @Autowired
    private LendEngineService lendEngineService;

    @Autowired
    private ChannelConfigService channelConfigService;

    @Autowired
    private LendTrialRecordRepository lendTrialRecordRepository;


    /**
     * 借款路由
     *
     * @param lendRouteBO 借款路由请求
     * @return 借款路由结果
     */
    public LendRouteInfoBO lendRoute(LendRouteBO lendRouteBO) {
        if (Objects.equals(ApiBusinessTypeEnum.API_ASSET, lendRouteBO.getBusinessType())) {
            LendRouteInfoBO lendRouteInfo = this.lendRouteHeavy(lendRouteBO);
            return lendRouteInfo.setUid(lendRouteBO.getUid())
                    .setCouponId(lendRouteBO.getCouponId())
                    .setLendAccountType(ApiBusinessTypeEnum.API_ASSET.name())
                    .setRouteBizSerial(lendRouteBO.getBizSerial());
        }
        if (Objects.equals(ApiBusinessTypeEnum.API_LIGHT, lendRouteBO.getBusinessType())) {
            LendRouteInfoBO lendRouteInfo = this.lendRouteLight(lendRouteBO);
            return lendRouteInfo.setUid(lendRouteBO.getUid())
                    .setCouponId(lendRouteBO.getCouponId())
                    .setLendAccountType(ApiBusinessTypeEnum.API_LIGHT.name());
        }
        throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR);
    }

    /**
     * 重资产借款路由
     *
     * @param lendRouteBO 借款路由请求
     * @return 借款路由结果
     */
    public LendRouteInfoBO lendRouteHeavy(LendRouteBO lendRouteBO) {
        // todo: 权益路由
        LendRouteInfoBO lendRouteInfo = lendEngineService.lendRoute(lendRouteBO);

        if (lendRouteInfo == null) {
            throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR.getCode(), "调用用户资方路由接口错误");
        }
        if (lendRouteInfo.getRespCode() == LeLendRouteResponseEnum.SUCCESS.getCode()) {
            return lendRouteInfo;
        }
        if (lendRouteInfo.getRespCode() == LeLendRouteResponseEnum.NO_ROUTE_RESULT.getCode()) {
            LendRouteBO anotherLendRouteBO = JSON.parseObject(JSON.toJSONString(lendRouteBO), LendRouteBO.class);
            anotherLendRouteBO.setAmount(null)
                    .setStage(null);
            lendRouteInfo = lendEngineService.lendRoute(anotherLendRouteBO);
            if (lendRouteInfo == null || lendRouteInfo.getRespCode() != LeLendRouteResponseEnum.SUCCESS.getCode()) {
                String msg = lendRouteInfo != null ? lendRouteInfo.getRespMsg() : ResponseEnum.LEND_ROUTE_ERROR.getMsg();
                throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR.getCode(), msg);
            }
            Integer amount = lendRouteBO.getAmount();
            if (amount != null && lendRouteInfo.getMaxLend() != null && amount > lendRouteInfo.getMaxLend()) {
                throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR.getCode(),
                        String.format("单笔最多可借%s元，超过可分下一笔借出", lendRouteInfo.getMaxLend() / 100));
            }
            //校验期数
            lendRouteCheckStage(lendRouteInfo, lendRouteBO.getStage(), lendRouteBO.getChannel());
            return lendRouteInfo;
        }

        if (lendRouteInfo.getRespCode() == LeLendRouteResponseEnum.ADMISSION_RESULT_EMPTY.getCode()) {
            // 21000:资方准入过滤结果为空
            // 话术：抱歉！未能成功匹配到合适的借款产品，建议您更改借款金额或期数提高匹配借款产品成功率
            throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR.getCode(), "资方准入过滤结果为空");
        }
        throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR.getCode(), lendRouteInfo.getRespMsg());
    }


    /**
     * 借款路由校验期数
     *
     * @param lendRouteInfo 借款路由结果
     * @param stage         期数
     * @param channel       渠道
     */
    public void lendRouteCheckStage(LendRouteInfoBO lendRouteInfo, Integer stage, String channel) {
        List<Integer> enableList = Lists.newArrayList();
        List<Integer> defaultEnableList = Lists.newArrayList();
        List<LendRouteInfoBO.StageBo> stageBos = lendRouteInfo.getStageList();
        for (LendRouteInfoBO.StageBo stageBo : stageBos) {
            if (!stageBo.isEnable()) {
                continue;
            }
            enableList.add(stageBo.getStage());
            if (stageBo.isDefaultStage()) {
                defaultEnableList.add(stageBo.getStage());
            }
        }

        if (stage != null && enableList.contains(stage)) {
            return;
        }

        LendConfig lendConfig = channelConfigService.getLendConfig(channel);
        //支持的期数
        List<Integer> channelDefaultStages = Optional.ofNullable(lendConfig).map(LendConfig::getLendStageList).orElse(new ArrayList<>());
        List<Integer> defaultEnableStages = defaultEnableList.stream().filter(channelDefaultStages::contains).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(defaultEnableStages)) {
            throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR.getCode(), String.format("请选择%s期", JSON.toJSONString(defaultEnableStages)));
        }

        List<Integer> enableStages = enableList.stream().filter(channelDefaultStages::contains).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(enableStages)) {
            throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR.getCode(), String.format("请选择%s期", enableStages));
        }
        throw new ApiBizException(ResponseEnum.LEND_ROUTE_ERROR.getCode(), "抱歉！未能成功匹配到合适的借款产品，建议您更改借款金额或期数提高匹配借款产品成功率");
    }

    /**
     * 轻资产借款路由
     *
     * @param lendRouteBO 借款路由请求
     * @return 借款路由结果
     */
    public LendRouteInfoBO lendRouteLight(LendRouteBO lendRouteBO) {
        // TODO 待实现
        return new LendRouteInfoBO();
    }

    /**
     * 获取缓存的借款路由结果
     *
     * @param channel     渠道
     * @param uid         uid
     * @param lendConfig  渠道借款配置
     * @param chooseEquity 权益试算
     * @return 缓存的借款路由结果
     */
    public LendRouteInfoBO getCachedLendRouteInfo(String channel, String uid, LendConfig lendConfig, Indicator chooseEquity) {
        Indicator cacheSwitch = lendConfig.getLendRouteCacheSwitch();
        if (Indicator.isFalse(cacheSwitch)) {
            // 不需要缓存
            return null;
        }
        Long cacheInterval = lendConfig.getLendRouteCacheInterval();
        if (cacheInterval == null || cacheInterval <= 0) {
            // 缓存时间小于等于0，不需要缓存
            return null;
        }
        // 小时->毫秒
        cacheInterval = Duration.ofHours(cacheInterval).toMillis();
        LendTrialRecord lendTrialRecord = lendTrialRecordRepository.findLastByChannelAndUid(channel, uid, LendTrialStatus.SUCCESS, chooseEquity);
        if (lendTrialRecord == null) {
            return null;
        }
        long timeInterval = Duration.between(LocalDateTime.now(), lendTrialRecord.getCreatedAt()).toMillis();
        // 超过缓存时间, 返回null；否则返回缓存数据
        return timeInterval > cacheInterval ? null : JSON.parseObject(lendTrialRecord.getLendRouteInfo(), LendRouteInfoBO.class);
    }
}
