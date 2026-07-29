package cn.caijiajia.channelcore.openapi.convert.ksjq.contract;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.convert.ksqb.contract.KSSceneAgreeConvertBaseService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 快手：协议列表查询
 *
 * @author liuchenglong
 * @date 2025-05-15 21:45
 */
@Service
public class KSJQSceneAgreeConvertServiceImpl extends KSSceneAgreeConvertBaseService implements IConvertService {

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
        if (!configsUtil.getChannelCoreSwitch(SystemConstant.KSJQ_ROUTENAME, SwitchEnum.SIGNED_CONTRACT_SWITCH_TO_API)) {
            return resp;
        }
        return super.reFormatUrlFromLoanSignContractResp(SystemConstant.KSJQ_ROUTENAME, request, resp);
    }

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
