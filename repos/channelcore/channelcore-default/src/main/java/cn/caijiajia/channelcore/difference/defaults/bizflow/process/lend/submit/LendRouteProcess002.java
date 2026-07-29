package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.LendRouteConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.util.MathUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/10/26 15:46
 */
@Slf4j
@Component("lendRouteprocess002")
public class LendRouteProcess002 extends BaseChannelProcess {
    @Resource
    private AccountServiceImpl accountServiceImpl;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        UserInfo userInfo = bizContext.getUserInfo();
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        //借款路由
        LendRouteOutBo lendRouteOutBo = lendTrackingService.tracking(bizContext, this::lendRoute,
                LendBizActionCode.TRADE_APILEND_LEND_ROUTE, userInfo.getUid(), userInfo.getChannel(),request.getLoanLifeToken());
        processContext.getRequestParam().setLendRouteOutBo(lendRouteOutBo);
        return createSuccessProcessResult();
    }


    private LendRouteOutBo lendRoute(BizContext bizContext){
        UserInfo userInfo = bizContext.getUserInfo();
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        LendRouteOutBo lendRouteOutBo = lendRouteV2(userInfo, request);
        //验证资方然后决定要不要调用借款提交
        if (lendRouteOutBo == null || StringUtils.isBlank(lendRouteOutBo.getAssetBank())) {
            log.info("用户未路由到资方 uid:{},channel:{}", userInfo.getUid(), userInfo.getChannel());
            throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_NOT_FIND.getCode()
                    , ChannelBusinessErrorEnum.USER_LEND_ROUTE_NOT_FIND.getMsg());
        }
        if (!(request.getAmount() >= lendRouteOutBo.getMinLend() && request.getAmount() <= lendRouteOutBo.getAvailableLimit() &&
                request.getAmount() <= lendRouteOutBo.getMaxLend())) {
            String errStr = CharSequenceUtil.format("借款提交金额不合法,超出访问. 大于等于:{} 小于等于:{} 小于等于:{}", lendRouteOutBo.getMinLend(),
                    lendRouteOutBo.getAvailableLimit(), lendRouteOutBo.getMaxLend());
            log.error(errStr);
            throw new ServiceException(ChannelBusinessErrorEnum.LIMIT_LESS.getCode(), "借款提交金额不合法");
        }

        return lendRouteOutBo;
    }

    private LendRouteOutBo lendRouteV2(UserInfo userInfo, LendSubmitRequest request) {
        LendRouteConfig lendRouteConfig = configs.getLendRouteConfig().get(userInfo.getChannel());
        if (Objects.nonNull(lendRouteConfig)) {
            LendTrailLog lendTrailLog = null;
            if (Indicator.isTrue(request.getChooseEquityLend())) {
                lendTrailLog = lendTrailLogWrapMapper.getEquityLendTrailLogByCuidAndChannelLatest(userInfo.getCuid(), userInfo.getChannel());
            } else {
                lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(userInfo.getCuid(), userInfo.getChannel());
            }
            if (Objects.nonNull(lendTrailLog) && StringUtils.isNotBlank(lendTrailLog.getLendRoute())
                    && MathUtils.equals(request.getAmount(),lendTrailLog.getAmount().intValue())
                    && MathUtils.equals(request.getStage(), lendTrailLog.getStage())
                    // 试算创建时间 + 配置间隔时间  >= 当前时间
                    && new DateTime(lendTrailLog.getCreatedAt()).plusMinutes(lendRouteConfig.getTimeInterval()).toDate().after(new Date())) {
                return JSON.parseObject(lendTrailLog.getLendRoute(),LendRouteOutBo.class);
            }
        }
        return lendRouteV1(userInfo, request);
    }

    private LendRouteOutBo lendRouteV1(UserInfo userInfo, LendSubmitRequest request) {
        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                .uid(userInfo.getUid()).channel(userInfo.getChannel()).build());
        if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
            return lendBasicService.getLendRoute(userInfo.getUid(), userInfo.getChannel(), request.getAmount(), request.getStage()
                    , userTradBusType.getBusineType(), userTradBusType.getLightAssetChannel(), request.getCouponId(), request.getChooseEquityLend());
        } else {
            return lendBasicService.getLendRoute(userInfo.getUid(), userInfo.getChannel(), request.getAmount(),
                    request.getStage(), null, null, request.getCouponId(), request.getChooseEquityLend());
        }
    }

    @Override
    public String getName() {
        return "借款路由";
    }
}
