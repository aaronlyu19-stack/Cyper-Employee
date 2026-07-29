package cn.caijiajia.channelcore.difference.bairong.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.contract.BaiRongSignRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.contract.BaiRongSignResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.ORDER_NOT_EXIST;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "sceneAgree")
public class BairongSceneAgreeConvert extends BairongGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("百融场景协议sceneAgree请求参数:{}", requestBody);
        BaiRongSignRequest baiRongSignRequest = JSONObject.parseObject(obj.toString(), BaiRongSignRequest.class);
        ValidateUtil.validate(baiRongSignRequest);
        SceneAgreeRequest sceneAgreeRequest=new SceneAgreeRequest();
        sceneAgreeRequest.setScenes(this.transScenes(baiRongSignRequest.getOptType()));
        UserApply userApply=userApplyWrapMapper.getUserApplyBySerial(baiRongSignRequest.getApplyId(),BairongSystemConstant.RouteName_Code);
        sceneAgreeRequest.setUserId(userApply==null?"":userApply.getCuid());
        sceneAgreeRequest.setUid(userApply==null?"":userApply.getUid());
        if("4".equals(baiRongSignRequest.getOptType())){
            LendOrder lendOrder = lendBasicService
                    .queryBySerialAndChannel(baiRongSignRequest.getApplyId(), BairongSystemConstant.RouteName_Code);
            if(lendOrder==null){
                throw new ServiceException(ORDER_NOT_EXIST);
            }
            sceneAgreeRequest.setOrderNo(lendOrder.getOrderNo());
        }
        return sceneAgreeRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        SceneAgreeResponse sceneAgreeResponse=(SceneAgreeResponse) obj;
        logger.info("百融场景协议 SceneAgreeResponse={} ", JSONObject.toJSON(sceneAgreeResponse));
        BaiRongSignResponse baiRongSignResponse=new BaiRongSignResponse();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos=sceneAgreeResponse.getSceneAgreementDtos();
        if(CollectionUtils.isNotEmpty(sceneAgreementDtos)){

            List<BaiRongSignResponse.SignVo> agreementList=new ArrayList<>();
            for(SceneAgreeResponse.SceneAgreementDto sceneAgreementDto:sceneAgreementDtos){
                if(sceneAgreementDto.getSceneAgreement()!=null && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())){
                    for(SceneAgreeResponse.ContractDto contractDto:sceneAgreementDto.getSceneAgreement().getAgreementList()){
                        BaiRongSignResponse.SignVo zhonganContractDto=BaiRongSignResponse.SignVo.builder()
                                .title(contractDto.getTitle())
                                .url(contractDto.getUrl())
                                .isShow(contractDto.getForcePopup()==1?1:2)
                                .templateCode(contractDto.getCode())
                                .build();
                        agreementList.add(zhonganContractDto);
                    }
                }
            }
            baiRongSignResponse.setList(agreementList);
        }

        return BairongOutDTO.success(JSONObject.toJSONString(baiRongSignResponse));
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        return super.exceptionConvert(throwable);
    }


    private List<String> transScenes(String scene){
        List<String> scenesList=new ArrayList<>();
        switch (scene){
            case "3":
                scenesList.add(ContractTypeEnum.BIND_CARD.name());
                break;
            case "1":
                scenesList.add(ContractTypeEnum.CREDIT_APPLY.name());
                break;
            case "2":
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
