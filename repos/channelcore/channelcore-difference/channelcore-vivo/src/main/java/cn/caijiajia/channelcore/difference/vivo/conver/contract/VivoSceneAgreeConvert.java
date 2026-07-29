package cn.caijiajia.channelcore.difference.vivo.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.contract.VivoContractUrlRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.contract.VivoContractUrlResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.ORDER_NOT_EXIST;

/**
 * @author xyq
 * @description VivoSceneAgreeConvert
 * @date 2022/06/20
 */
@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code,routeKey =  "sceneAgree")
public class VivoSceneAgreeConvert extends VivoGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IUserService userService;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoContractUrlRequest vivoContractUrlRequest = JSON.parseObject(obj.toString(), VivoContractUrlRequest.class);
        ValidateUtil.validate(vivoContractUrlRequest);
        String channel= HttpReqContextLocal.getChannel();
        String userId= StringUtils.EMPTY;
        String uid= StringUtils.EMPTY;
        UserInfo userInfo = userService.queryByCuidAndChannel(vivoContractUrlRequest.getOpenId(),channel);
        if(null!=userInfo){
            userId=userInfo.getCuid();
            uid = userInfo.getUid();
        }
        SceneAgreeRequest sceneAgreeRequest=new SceneAgreeRequest();
        sceneAgreeRequest.setUserId(userId);
        sceneAgreeRequest.setUid(uid);
        String scene=vivoContractUrlRequest.getScene();
        sceneAgreeRequest.setScenes(this.transScenes(scene));
        if("4".equals(scene)){
            LendOrder lendOrder = lendBasicService
                    .queryBySerialAndChannel(vivoContractUrlRequest.getTransRefNo(), VivoSystemConstant.RouteName_Code);
            if(lendOrder==null){
                throw new ServiceException(ORDER_NOT_EXIST);
            }
            sceneAgreeRequest.setOrderNo(lendOrder.getOrderNo());
        }
        HttpReqContextLocal.get().getArguments().put("vivoContractUrlRequest",vivoContractUrlRequest);
        return sceneAgreeRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        SceneAgreeResponse sceneAgreeResponse=(SceneAgreeResponse) obj;
        logger.info("VIVO场景协议 SceneAgreeResponse={} ", JSONObject.toJSON(sceneAgreeResponse));
        List<VivoContractUrlResponse.ProtocolInfo> protocolInfo=new ArrayList<>();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos=sceneAgreeResponse.getSceneAgreementDtos();
        if(CollectionUtils.isNotEmpty(sceneAgreementDtos)){
            for(SceneAgreeResponse.SceneAgreementDto sceneAgreementDto:sceneAgreementDtos){
                if(sceneAgreementDto.getSceneAgreement()!=null
                        && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())){
                    for(SceneAgreeResponse.ContractDto contractDto:sceneAgreementDto.getSceneAgreement().getAgreementList()){
                        protocolInfo.add(
                                VivoContractUrlResponse.ProtocolInfo.builder()
                                        .protocolName(contractDto.getTitle())
                                        .protocolUrl(contractDto.getUrl())
                                        .status("00")
                                        .displayMode(contractDto.getForcePopup()==1?1:2)
                                        .templateCode(contractDto.getCode())
                                        .build()
                        );
                    }
                }
            }
        }

        VivoContractUrlRequest vivoContractUrlRequest=(VivoContractUrlRequest)HttpReqContextLocal.get().getArguments().get("vivoContractUrlRequest");
        VivoContractUrlResponse vivoContractUrlResponse = VivoContractUrlResponse.builder()
                .openId(vivoContractUrlRequest.getOpenId())
                .creditRefNo(vivoContractUrlRequest.getCreditRefNo())
                .protocolInfo(protocolInfo)
                .partnerBusinessTime(DateUtil.getNewDate())
                .build();

        return VivoResponseBody.success(vivoContractUrlResponse);
    }

    private List<String> transScenes(String scene){
        List<String> scenesList=new ArrayList<>();
        switch (scene){
            case "2":
                scenesList.add(ContractTypeEnum.BIND_CARD.name());
                break;
            case "1":
                scenesList.add(ContractTypeEnum.CREDIT_APPLY.name());
                break;
            case "3":
                scenesList.add(ContractTypeEnum.LEND.name());
                break;
            case "4":
                scenesList.add(SceneCodeEnum.APPLY_STEP.name());
                scenesList.add(SceneCodeEnum.BINDCARD_STEP.name());
                scenesList.add(SceneCodeEnum.LOAN_STEP.name());
                break;
            default:
                break;
        }
        return scenesList;
    }

}
