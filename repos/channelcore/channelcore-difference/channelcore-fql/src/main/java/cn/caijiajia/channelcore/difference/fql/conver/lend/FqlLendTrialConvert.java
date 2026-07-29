package cn.caijiajia.channelcore.difference.fql.conver.lend;

import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendTrialRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendTrialResponse;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.LendTrialResp;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

@HttpHandlerConvertor(routeName = FQL_ROUTENAME, routeKey = "fqlLendTrial")
public class FqlLendTrialConvert extends FqlGroovyHttpConvertor {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        FqlLendTrialRequest lendTrialRequest = JSON
                .parseObject(obj.toString(), FqlLendTrialRequest.class);
        long beginTime = System.currentTimeMillis();
        ValidateUtil.validate(lendTrialRequest);
        logger.info("试算静态验证成功,cost:{}", System.currentTimeMillis() - beginTime);
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigV1(FQL_ROUTENAME);
        return LendTrialRequest.builder()
                .userId(lendTrialRequest.getOpenId())
                .requestNo(UuidUtil.uuid())
                .productId(channelConfig.getChannelBaseConfig().getProductId())
                .amount(NumberUtil.yuan2Fen(lendTrialRequest.getAmount()))
                .termUnit(2)
                .stage(3)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlLendTrialResponse)obj;
    }

}
