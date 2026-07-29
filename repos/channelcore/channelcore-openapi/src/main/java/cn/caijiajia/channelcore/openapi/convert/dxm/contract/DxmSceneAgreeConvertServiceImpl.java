package cn.caijiajia.channelcore.openapi.convert.dxm.contract;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmSceneAgreeResponse;
import cn.caijiajia.channelcore.service.bo.common.ContractCodeConfig;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;


/**
 * <pre>
 * 小赢快贷用户进件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class DxmSceneAgreeConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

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
        SceneAgreeRequest sceneAgreeRequest = (SceneAgreeRequest) request;
        SceneAgreeResponse sceneAgreeResponse = (SceneAgreeResponse) responseBody;
        List<DxmSceneAgreeResponse.ProtocolInfo> protocolInfoList = Lists.newArrayList();
        if (Objects.nonNull(sceneAgreeResponse) && CollectionUtils.isNotEmpty(sceneAgreeResponse.getSceneAgreementDtos())) {
            sceneAgreeResponse.getSceneAgreementDtos().forEach(sceneAgreementDto -> {
                if (Objects.nonNull(sceneAgreementDto.getSceneAgreement()) && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())) {
                    sceneAgreementDto.getSceneAgreement().getAgreementList().forEach(contractDto -> {
                        ContractCodeConfig contractCodeConfig = configsUtil.contractCodeConfigByScene(SystemConstant.DXM_ROUTENAME, sceneAgreeRequest.getScenes().get(0), contractDto.getCode());
                        if (Objects.nonNull(contractCodeConfig)) {
                            protocolInfoList.add(DxmSceneAgreeResponse.ProtocolInfo.builder()
                                    .protocolType(contractCodeConfig.getCode())
                                    .protocolId(String.valueOf(contractDto.getContractId()))
                                    .protocolName(StringUtils.defaultIfBlank(contractCodeConfig.getTitle(), contractDto.getTitle()))
                                    .isForceRead(1 == contractDto.getForcePopup() ? 1 : 0)
                                    .order(contractCodeConfig.getOrder())
                                    .build());
                        }
                    });
                }
            });
        }

        protocolInfoList.sort(Comparator.comparing(DxmSceneAgreeResponse.ProtocolInfo::getOrder));

        protocolInfoList.forEach(e->e.setOrder(null));

        DxmSceneAgreeResponse dxmSceneAgreeResponse = DxmSceneAgreeResponse.builder()
                .funderNum((Integer) JSONPath.read(JSON.toJSONString(resp), "$.data.bizMsg.funderNum"))
                .protocolList(protocolInfoList)
                .build();
        return super.success(dxmSceneAgreeResponse);
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
