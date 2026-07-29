package cn.caijiajia.channelcore.difference.zhongan.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.contract.ZhonganSceneAgreeRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.contract.ZhonganSceneAgreeResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.ORDER_NOT_EXIST;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "sceneAgree")
public class ZhonganSceneAgreeConvert extends ZhonganGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IUserService userService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("众安场景协议请求参数:{}", requestBody);
        ZhonganSceneAgreeRequest zhonganSceneAgreeRequest = JSONObject.parseObject(requestBody, ZhonganSceneAgreeRequest.class);
        ValidateUtil.validate(zhonganSceneAgreeRequest);
        SceneAgreeRequest sceneAgreeRequest=new SceneAgreeRequest();
        sceneAgreeRequest.setScenes(this.transScenes(zhonganSceneAgreeRequest.getScene()));
        UserInfo userInfo = userService.queryByCuidAndChannel(zhonganSceneAgreeRequest.getThirdUserNo(), ZhonganSystemConstant.RouteName_Code);
        sceneAgreeRequest.setUserId(userInfo==null?"":userInfo.getCuid());
        sceneAgreeRequest.setUid(userInfo==null?"":userInfo.getUid());
        if("loanSuccess".equals(zhonganSceneAgreeRequest.getScene())){
            LendOrderExt lendOrderExt = lendBasicService
                    .queryExtBySerialAndChannel(zhonganSceneAgreeRequest.getLoanOuterNo(), ZhonganSystemConstant.RouteName_Code);
            if(lendOrderExt==null){
                throw new ServiceException(ORDER_NOT_EXIST);
            }
            sceneAgreeRequest.setOrderNo(lendOrderExt.getOrderNo());
            sceneAgreeRequest.setAssetBank(lendOrderExt.getBank());
        }
        return sceneAgreeRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        SceneAgreeResponse sceneAgreeResponse=(SceneAgreeResponse) obj;
        logger.info("众安场景协议 SceneAgreeResponse={} ", JSONObject.toJSON(sceneAgreeResponse));
        ZhonganSceneAgreeResponse zhonganSceneAgreeResponse=new ZhonganSceneAgreeResponse();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos=sceneAgreeResponse.getSceneAgreementDtos();
        ZhonganSceneAgreeResponse.SceneAgreementDto zhonganSceneAgreementDto=new ZhonganSceneAgreeResponse.SceneAgreementDto();
        if(CollectionUtils.isNotEmpty(sceneAgreementDtos)){
            List<ZhonganSceneAgreeResponse.ContractDto> agreementListAll=new ArrayList<>();
            for(SceneAgreeResponse.SceneAgreementDto sceneAgreementDto:sceneAgreementDtos){
                List<ZhonganSceneAgreeResponse.ContractDto> agreementList=new ArrayList<>();
                if(sceneAgreementDto.getSceneAgreement()!=null && CollectionUtils.isNotEmpty(sceneAgreementDto.getSceneAgreement().getAgreementList())){
                    for(SceneAgreeResponse.ContractDto contractDto:sceneAgreementDto.getSceneAgreement().getAgreementList()){
                        ZhonganSceneAgreeResponse.ContractDto zhonganContractDto=ZhonganSceneAgreeResponse.ContractDto.builder()
                                .title(contractDto.getTitle())
                                .url(contractDto.getUrl())
                                .forcePopup(contractDto.getForcePopup())
                                .popupTime(contractDto.getPopupTime())
                                .build();
                        agreementList.add(zhonganContractDto);
                    }
                }
//                BeanUtil.copyProperties(agreementList,agreementList);
                agreementListAll.addAll(agreementList);
            }
            zhonganSceneAgreementDto.setAgreementList(agreementListAll);
            zhonganSceneAgreeResponse.setSceneAgreementDto(zhonganSceneAgreementDto);
        }
        if(CollectionUtils.isEmpty(zhonganSceneAgreementDto.getAgreementList())){
            logger.error("众安场景协议返回为空");
        }
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(zhonganSceneAgreeResponse);
        return zhonganResponseBody;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        return super.exceptionConvert(throwable);
    }


    private List<String> transScenes(String scenes){
        String[] scenesArr=scenes.split(",");
        List<String> scenesList=new ArrayList<>();
        for(String scene:scenesArr){
            switch (scene){
                case "bindDebitCard":
                    scenesList.add(ContractTypeEnum.BIND_CARD.name());
                    break;
                case "credit":
                    scenesList.add(ContractTypeEnum.CREDIT_APPLY.name());
                    break;
                case "loan":
                    scenesList.add(ContractTypeEnum.LEND.name());
                    break;
                case "loanSuccess":
                    scenesList.add(SceneCodeEnum.APPLY_STEP.name());
                    scenesList.add(SceneCodeEnum.BINDCARD_STEP.name());
                    scenesList.add(SceneCodeEnum.LOAN_STEP.name());
                    break;
                default:
                    break;

            }
        }
        return scenesList;
    }
}
