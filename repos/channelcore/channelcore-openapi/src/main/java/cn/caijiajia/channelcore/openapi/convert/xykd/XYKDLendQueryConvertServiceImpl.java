package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import com.alibaba.fastjson.JSONPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 小赢卡单借款查询
 *
 * @author liuchenglong
 * @date 2025-11-07 17:29
 */
@Service
public class XYKDLendQueryConvertServiceImpl extends BaseConvertService implements IConvertService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String scene() {
        return RouteKey.LEND_QUERY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        if (!(responseBody instanceof LendQueryResponse)) {
            return resp;
        }
        LendQueryResponse lendQueryResponse = (LendQueryResponse) responseBody;
        String channel = channel();
        boolean isAmcOrder = Indicator.Y.name().equals(lendQueryResponse.getWhetherAmc());
        boolean useFixedRate = configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE);
        // 是AMC订单 & 使用固定利率
        if (isAmcOrder && useFixedRate) {
            JSONPath.set(resp, "$.content.data.yearRate", new BigDecimal("0.2399"));
        }
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}
