package cn.caijiajia.channelcore.openapi.convert.ksqb.contract;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 快手钱包：协议列表查询
 *
 * @author liuchenglong
 * @date 2025-05-15 17:18
 */
@Slf4j
@Service
public class KSQBSceneAgreeConvertServiceImpl extends KSSceneAgreeConvertBaseService implements IConvertService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String scene() {
        return RouteKey.SCENE_AGREE;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        if (!configsUtil.getChannelCoreSwitch(SystemConstant.KSQB_ROUTENAME, SwitchEnum.SIGNED_CONTRACT_SWITCH_TO_API)) {
            return resp;
        }
        return super.reFormatUrlFromLoanSignContractResp(SystemConstant.KSQB_ROUTENAME, request, resp);
    }

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
}
