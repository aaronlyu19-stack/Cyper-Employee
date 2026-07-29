package cn.caijiajia.channelcore.difference.aqy.conver.contract;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.aqy.constants.contract.ContractType;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.contract.AqySceneAgreeRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.contract.AqySceneAgreeResponse;
import cn.caijiajia.channelcore.difference.aqy.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


/**
 * <pre>
 * 协议列表查询参数转换
 * </pre>
 */
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "sceneAgree")
public class AqySceneAgreeConvertor extends AqyGroovyHttpConvertor {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        AqySceneAgreeRequest aqySceneAgreeRequest = JSON.parseObject(requestBody, AqySceneAgreeRequest.class);
        ValidateUtil.validate(aqySceneAgreeRequest);
        // 映射协议类型
        ContractType contractType = ContractType.valueFrom(aqySceneAgreeRequest.getScene());
        PreconditionUtil.checkArgument(contractType != null, () -> new ParamConvertException("contractType Illegal"));
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;

        UserInfo userInfo = userService.queryByCuidAndChannel(aqySceneAgreeRequest.getUserId(), SystemConstant.AQY_ROUTENAME);
        if (null != userInfo) {
            userId = userInfo.getCuid();
            uid = userInfo.getUid();
        }
        // 构建协议请求
        SceneAgreeRequest sceneAgreeRequest = new SceneAgreeRequest();
        sceneAgreeRequest.setUserId(userId);
        sceneAgreeRequest.setUid(uid);
        sceneAgreeRequest.setScenes(contractType.getSceneCodes());
        if (ContractType.REPAY.equals(contractType)) {
            final String orderId = aqySceneAgreeRequest.getThirdOrderNo();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(orderId), () -> new ParamConvertException("orderId Illegal"));
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(orderId, SystemConstant.AQY_ROUTENAME);
            PreconditionUtil.checkArgument(lendOrder != null, () -> new ParamConvertException("orderId Illegal"));
            sceneAgreeRequest.setOrderNo(lendOrder.getOrderNo());
        }
        return sceneAgreeRequest;

    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof SceneAgreeResponse, () -> new ParamConvertException("SceneAgreeResponse Illegal"));
        SceneAgreeResponse sceneAgreeResponse = (SceneAgreeResponse) obj;

        List<AqySceneAgreeResponse.SceneAgreement> contracts = new ArrayList<>();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos = sceneAgreeResponse.getSceneAgreementDtos();
        if (CollectionUtils.isNotEmpty(sceneAgreementDtos)) {
            for (SceneAgreeResponse.SceneAgreementDto sceneAgreementDto : sceneAgreementDtos) {
                if (sceneAgreementDto.getSceneAgreement() != null
                        && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())) {
                    final Integer isDefaultSelect = sceneAgreementDto.getSceneAgreement().getIsDefaultSelect();
                    for (SceneAgreeResponse.ContractDto contractDto : sceneAgreementDto.getSceneAgreement().getAgreementList()) {
                        final Integer forcePopup = contractDto.getForcePopup();

                        contracts.add(AqySceneAgreeResponse.SceneAgreement.builder()
                                .title(contractDto.getTitle())
                                .contractUrl(contractDto.getUrl())
                                .defaultSelect(isDefaultSelect)
                                .forcePopup(forcePopup)
                                .popupTime(contractDto.getPopupTime())
                                .build());
                    }
                }
            }
        }
        return AqySceneAgreeResponse.aqySceneAgreeResponseBuilder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .sceneAgreements(contracts)
                .build();
    }
}
