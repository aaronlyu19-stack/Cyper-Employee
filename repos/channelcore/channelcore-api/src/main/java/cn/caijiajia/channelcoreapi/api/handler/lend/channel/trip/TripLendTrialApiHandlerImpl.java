package cn.caijiajia.channelcoreapi.api.handler.lend.channel.trip;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.channel.trip.TripLendTrialResp;
import cn.caijiajia.channelcoreapi.api.handler.lend.LendTrialApiHandlerImpl;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcoreapi.constants.Method.TRIP_LEND_TRIAL;

/**
 * 携程借款试算
 *
 */
@Slf4j
@Service
public class TripLendTrialApiHandlerImpl implements IApiHandler<LendTrialReq, TripLendTrialResp> {

    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private LendTrialApiHandlerImpl lendTrialApiHandlerImpl;

    @Override
    public String method() {
        return TRIP_LEND_TRIAL.getMethod();
    }

    @Override
    public TripLendTrialResp handle(LendTrialReq lendTrialReq) {
        LendConfig lendConfig = channelConfigService.getLendConfig(lendTrialReq.getChannel());
        List<Integer> supportLendStage = Optional.ofNullable(lendConfig).map(LendConfig::getLendStageList).orElse(Lists.newArrayList());
        List<LendTrialResp> lendTrialRespList = supportLendStage.stream().map(stage -> {
            lendTrialReq.setStage(stage);
            return lendTrialApiHandlerImpl.handle(lendTrialReq);
        }).collect(Collectors.toList());

        return TripLendTrialResp.builder().lendTrialRespList(lendTrialRespList).build();
    }

    @Override
    public Class<LendTrialReq> requestClass() {
        return LendTrialReq.class;
    }
}
