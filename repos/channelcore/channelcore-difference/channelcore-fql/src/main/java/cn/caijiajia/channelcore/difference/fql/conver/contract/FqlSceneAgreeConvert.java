package cn.caijiajia.channelcore.difference.fql.conver.contract;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.fql.constants.contract.ContractType;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlSceneAgreeRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlSceneAgreeResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:10
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "sceneAgree")
public class FqlSceneAgreeConvert extends FqlGroovyHttpConvertor {

    @Resource
    private IUserService userService;

    @Override
    public Request convertorToRequest(Object obj) {
        FqlSceneAgreeRequest fqlSceneAgreeRequest = JSON.parseObject(obj.toString(), FqlSceneAgreeRequest.class);
        ValidateUtil.validate(fqlSceneAgreeRequest);

        if(fqlSceneAgreeRequest.getScenes().contains("4")){
            PreconditionUtil.checkArgument(Objects.nonNull(fqlSceneAgreeRequest.getAmount()), () -> new ParamConvertException("借款金额不能为空"));
            PreconditionUtil.checkArgument(Objects.nonNull(fqlSceneAgreeRequest.getFqNum()), () -> new ParamConvertException("借款期数不能为空"));
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(fqlSceneAgreeRequest.getUsage()), () -> new ParamConvertException("借钱用途不能为空"));
        }

        // 映射协议类型
        List<String> sceneCodes = new ArrayList<>();
        JSON.parseArray(fqlSceneAgreeRequest.getScenes(),Integer.class).forEach(e -> {
            ContractType contractType = ContractType.valueFrom(e);
            if(Objects.nonNull(contractType)){
                sceneCodes.addAll(contractType.getSceneCodes());
            }
        });

        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;
        UserInfo userInfo = userService.queryByCuidAndChannel(fqlSceneAgreeRequest.getOpenId(), SystemConstant.FQL_ROUTENAME);
        if (Objects.nonNull(userInfo)) {
            userId = userInfo.getCuid();
            uid = userInfo.getUid();
        }

        // 构建协议请求
        SceneAgreeRequest sceneAgreeRequest = new SceneAgreeRequest();
        sceneAgreeRequest.setUserId(userId);
        sceneAgreeRequest.setUid(uid);
        sceneAgreeRequest.setScenes(sceneCodes);
        sceneAgreeRequest.setLoanPurpose(fqlSceneAgreeRequest.getUsage());
        sceneAgreeRequest.setOuterCreditApplyNo(fqlSceneAgreeRequest.getCreditFlowId());

        return sceneAgreeRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof SceneAgreeResponse, () -> new ParamConvertException("SceneAgreeResponse Illegal"));
        SceneAgreeResponse sceneAgreeResponse = (SceneAgreeResponse) obj;
        List<FqlSceneAgreeResponse.Item> contracts = new ArrayList<>();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos = sceneAgreeResponse.getSceneAgreementDtos();
        if (CollectionUtils.isNotEmpty(sceneAgreementDtos)) {
            for (SceneAgreeResponse.SceneAgreementDto sceneAgreementDto : sceneAgreementDtos) {
                if (sceneAgreementDto.getSceneAgreement() != null && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())) {
                    for (SceneAgreeResponse.ContractDto contractDto : sceneAgreementDto.getSceneAgreement().getAgreementList()) {
                        contracts.add(FqlSceneAgreeResponse.Item.builder()
                                .protocolName(contractDto.getTitle())
                                .protocolUrl(contractDto.getUrl())
                                .isShow(1 == contractDto.getForcePopup() ? 1 : 2)
                                .build());
                    }
                }
            }
        }
        return FqlSceneAgreeResponse.builder()
                .protocolUrlList(contracts)
                .build();
    }


}