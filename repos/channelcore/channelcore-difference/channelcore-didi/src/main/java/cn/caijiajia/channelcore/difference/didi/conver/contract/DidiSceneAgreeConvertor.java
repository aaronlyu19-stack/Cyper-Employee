package cn.caijiajia.channelcore.difference.didi.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.contract.DidiContractUrlRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.contract.DidiContractUrlResponse;
import cn.caijiajia.channelcore.difference.didi.enums.ContractType;
import cn.caijiajia.channelcore.difference.didi.enums.DidiContractTypeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/12/6 14:33
 */
@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "sceneAgree")
public class DidiSceneAgreeConvertor extends DidiGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiContractUrlRequest didiContractUrlRequest = JSON.parseObject(obj.toString(), DidiContractUrlRequest.class);
        ValidateUtil.validate(didiContractUrlRequest);
        // 映射协议类型
        ContractType contractType = convertContractType(didiContractUrlRequest.getContractType());
        if(Objects.isNull(contractType)){
            logger.warn("滴滴 sceneAgree 未匹配到对应的 contractType ：{},{}",didiContractUrlRequest.getApplicationId(), didiContractUrlRequest.getContractType());
            throw new ServiceException(ChannelBusinessErrorEnum.CONTRACT_NO_MATCH);
        }
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;
        UserApply userApply=userApplyWrapMapper.getUserApplyBySerial(didiContractUrlRequest.getApplicationId(),DidiSystemConstant.RouteName_Code);
        if (null != userApply) {
            userId = userApply.getCuid();
            uid = userApply.getUid();
        }
        // 构建协议请求
        SceneAgreeRequest sceneAgreeRequest = new SceneAgreeRequest();
        sceneAgreeRequest.setUserId(userId);
        sceneAgreeRequest.setUid(uid);
        sceneAgreeRequest.setScenes(contractType.getSceneCodes());
        return sceneAgreeRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        SceneAgreeResponse sceneAgreeResponse = (SceneAgreeResponse) obj;
        List<DidiContractUrlResponse.ProtocolInfo> protocolInfoList=new ArrayList<>();
        sceneAgreeResponse.getSceneAgreementDtos().forEach(sceneAgreementDto->{
            SceneAgreeResponse.SceneAgreement sceneAgreement = sceneAgreementDto.getSceneAgreement();
            sceneAgreement.getAgreementList().forEach(contractDto -> {
                DidiContractUrlResponse.ProtocolInfo  protocolInfo = DidiContractUrlResponse.ProtocolInfo.builder()
                        .forceRead(1 == contractDto.getForcePopup())
                        .contractContent(contractDto.getUrl())
                        .contractLabel(contractDto.getTitle())
                        .contractType("URL")
                        .defaultChosen(1 == sceneAgreement.getIsDefaultSelect())
                        .build();
                protocolInfoList.add(protocolInfo);
            });
        });
        return DidiContractUrlResponse.builder()
                .contractList(protocolInfoList)
                .build();

    }


    /**
     * didi scene
     *  CREDIT: 授信    有
     *  CHANGE_CARD: 绑卡    有
     *  APPLY: 借款    有
     *  4: 还款
     *
     * hb return
     *      1:     注册
     *      2:     借款
     *      3：    绑卡
     *      4：    还款
     *      5:     授信
     * */
    private ContractType convertContractType(String contractType){
        DidiContractTypeEnum didiContractTypeEnum=DidiContractTypeEnum.valueOf(contractType);
        switch (didiContractTypeEnum){
            case CREDIT:
                return ContractType.CREDIT;
            case CHANGE_CARD:
                return ContractType.BIND_CARD;
            case APPLY:
                return ContractType.LEND;
            default:
                break;
        }
        return null;
    }

}
