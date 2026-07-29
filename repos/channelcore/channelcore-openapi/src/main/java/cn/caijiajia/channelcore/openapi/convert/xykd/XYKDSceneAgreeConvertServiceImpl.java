package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 小赢卡贷协议查询转换
 *
 * @author liuchenglong
 * @date 2025-10-23 15:07
 */
@Service
public class XYKDSceneAgreeConvertServiceImpl extends BaseConvertService implements IConvertService {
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
        if (!(request instanceof SceneAgreeRequest)) {
            return resp;
        }

        SceneAgreeRequest sceneAgreeRequest = (SceneAgreeRequest) request;
        List<String> scenes = sceneAgreeRequest.getScenes();

        // 如果只请求AMC协议，清空contractList
        if (scenes != null && scenes.size() == 1 && ContractTypeEnum.AMC.name().equals(scenes.get(0))) {
            JSONPath.set(resp, "$.content.data.contractList", Collections.emptyList());
        }
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

}
