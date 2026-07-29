package cn.caijiajia.channelcore.difference.yzf.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.contract.YzfSceneAgreeRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.contract.YzfSceneAgreeResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;


/**
 * 协议列表查询参数转换
 */
@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "sceneAgree")
public class YzfSceneAgreeConvertor extends YzfGroovyHttpConvertor {

    @Resource
    private IUserService userService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        YzfSceneAgreeRequest yzfSceneAgreeRequest = JSON.parseObject(requestBody, YzfSceneAgreeRequest.class);
        ValidateUtil.validate(yzfSceneAgreeRequest);
        String uid = StringUtils.EMPTY;
        UserInfo userInfo = userService.queryByCuidAndChannel(yzfSceneAgreeRequest.getUserId(), YzfSystemConstant.RouteName_Code);
        if (null != userInfo) {
            uid = userInfo.getUid();
        }
        // 构建协议请求
        SceneAgreeRequest sceneAgreeRequest = new SceneAgreeRequest();
        sceneAgreeRequest.setUserId(yzfSceneAgreeRequest.getUserId());
        sceneAgreeRequest.setUid(uid);
        sceneAgreeRequest.setScenes(yzfSceneAgreeRequest.getScenes());
        return sceneAgreeRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof SceneAgreeResponse, () -> new BizException("SceneAgreeResponse Illegal"));
        SceneAgreeResponse sceneAgreeResponse = (SceneAgreeResponse) obj;
        List<YzfSceneAgreeResponse.ContractInfo> contracts = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(sceneAgreeResponse.getSceneAgreementDtos())) {
            sceneAgreeResponse.getSceneAgreementDtos().forEach(sceneAgreementDto -> {
                SceneAgreeResponse.SceneAgreement sceneAgreement = sceneAgreementDto.getSceneAgreement();
                if (Objects.nonNull(sceneAgreement) && CollectionUtils.isNotEmpty(sceneAgreement.getAgreementList())) {
                    sceneAgreement.getAgreementList().forEach(contractDto -> {
                        YzfSceneAgreeResponse.ContractInfo contractInfo = new YzfSceneAgreeResponse.ContractInfo();
                        contractInfo.setTitle(contractDto.getTitle());
                        contractInfo.setContractUrl(contractDto.getUrl());
                        contractInfo.setForcePopup(contractDto.getForcePopup());
                        contracts.add(contractInfo);
                    });
                }
            });
        }
        YzfSceneAgreeResponse yzfSceneAgreeResponse = new YzfSceneAgreeResponse();
        yzfSceneAgreeResponse.setResult(StringUtils.isNotBlank(sceneAgreeResponse.getResult()) ? sceneAgreeResponse.getResult() : RespChannelCoreCode.STATUS_S.getCode());
        yzfSceneAgreeResponse.setReasonMsg(sceneAgreeResponse.getReasonMsg());
        yzfSceneAgreeResponse.setReasonCode(sceneAgreeResponse.getReasonCode());
        yzfSceneAgreeResponse.setContracts(contracts);
        return yzfSceneAgreeResponse;

    }
}
