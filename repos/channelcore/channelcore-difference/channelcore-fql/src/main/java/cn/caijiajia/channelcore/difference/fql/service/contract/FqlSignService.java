package cn.caijiajia.channelcore.difference.fql.service.contract;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlSignResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/3/28 17:27
 */
@Service
public class FqlSignService {
    public FqlSignResponse buildFqlSignResponse(SceneAgreeResponse sceneAgreeResponse){

        List<FqlSignResponse.Item> contracts = new ArrayList<>();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos = sceneAgreeResponse.getSceneAgreementDtos();
        if (CollectionUtils.isNotEmpty(sceneAgreementDtos)) {
            for (SceneAgreeResponse.SceneAgreementDto sceneAgreementDto : sceneAgreementDtos) {
                if (sceneAgreementDto.getSceneAgreement() != null && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())) {
                    for (SceneAgreeResponse.ContractDto contractDto : sceneAgreementDto.getSceneAgreement().getAgreementList()) {
                        contracts.add(FqlSignResponse.Item.builder()
                                .protocolName(contractDto.getTitle())
                                .protocolUrl(contractDto.getUrl())
                                .build());
                    }
                }
            }
        }
        return FqlSignResponse.builder()
                .protocolUrlList(contracts)
                .signState(CollectionUtils.isNotEmpty(contracts) ? 1 : 0)
                .build();
    }
}
