package cn.caijiajia.channelcore.difference.defaults.handle.contract;

import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.bankgateway.common.req.ListContractUrlReq;
import cn.caijiajia.bankgateway.common.resp.ListContractUrlResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.contract.ContractListReq;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.contract.ContractVo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.contract.IContractService;
import cn.caijiajia.channelcore.service.common.contract.ISignService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author by xyq
 * @Classname SceneAgreeHandlerService
 * @Description by 环节获取协议接口 【贷前+贷后】
 * @Date 20220413
 */
@RestFulHandler(name = "sceneAgree", describe = "【接口】合同地址服务")
public class SceneAgreeHandlerService extends AbsRestFulHandlerService<SceneAgreeRequest, SceneAgreeResponse> {
    @Resource
    private ConfigsUtil configsUtil;

    @Autowired
    private IContractService contractService;

    @Autowired
    private ISignService signService;

    @Autowired
    private Configs configs;

    @Resource
    private AccountServiceImpl accountServiceImpl;

    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;

    @Override
    public void verifyParameter(SceneAgreeRequest request) throws BizException {

    }

    @Override
    public SceneAgreeResponse handle(SceneAgreeRequest request) throws ServiceException {
        String channel=HttpReqContextLocal.getChannel();
        List<SceneAgreeResponse.SceneAgreementDto> sceneAgreementDtos=new ArrayList<>();
        SceneAgreeResponse sceneAgreeResponse=new SceneAgreeResponse();
        List<String> scenes=request.getScenes();
        if (StringUtils.isNotBlank(request.getUserId()) && StringUtils.isBlank(request.getUid())) {
            UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(request.getUserId(), channel);
            if (userInfo == null) {
                throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                        ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
            }
            request.setUid(userInfo.getUid());
        }
        if(CollectionUtils.isNotEmpty(scenes)){
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
            final List<String> contractForcePopup = channelConfig.getContractConfig().getForcePopupContractList();
            String signUrlPrefix = channelConfig.getContractConfig().getSignUrlPrefix();
            Map<String,List<SignUrlResponse.SignVo>> sceneSigns=null;
            ///////判断当前用户是否是轻资产并且只有借钱环节和绑卡环节才替换
            UserTradBusineTypeOutBo userTradBusType = null;
            if (StringUtils.isNotBlank(request.getUid())) {
                userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                        .uid(request.getUid()).channel(channel).build());
            }

            for(String scene:scenes){
                SceneAgreeResponse.SceneAgreementDto sceneAgreementDto=new SceneAgreeResponse.SceneAgreementDto();
                SceneAgreeResponse.SceneAgreement sceneAgreement=new SceneAgreeResponse.SceneAgreement();
                List<SceneAgreeResponse.ContractDto> agreementList=new ArrayList<>();
                // 贷前协议
                if(ContractTypeEnum.isContainScene(scene)) {

                    if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name()
                            .equals(userTradBusType.getBusineType()) && "true".equals(configsUtil.getChannelcoreOnoffMap().get("contractLendLightShowOff"))
                            && ("LEND".equals(scene) || "BIND_CARD".equals(scene))) {

                        LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(request.getUserId()
                                , HttpReqContextLocal.getChannel());
                        if (lendTrailLog == null) break;
                        ListContractUrlReq urlReq = new ListContractUrlReq();
                        urlReq.setUid(request.getUid());
                        urlReq.setStage(lendTrailLog.getStage());
                        urlReq.setContractType("LOAN_PROTOCOL");
                        urlReq.setBankEnum(userTradBusType.getLightAssetChannel());
                        ListContractUrlResp urlResp = bankGatewayProxyService.buildMultiContractUrl(urlReq);
                        List<ListContractUrlResp.Contract> contracts = (urlResp == null) ? new ArrayList<>() : urlResp.getContractList();
                        if (contracts.isEmpty()) break;
                        ListContractUrlResp.Contract contract = contracts.get(0);
                        SceneAgreeResponse.ContractDto contractDto = new SceneAgreeResponse.ContractDto();
                        contractDto.setCode(null);
                        contractDto.setTitle(contract.getContractName());
                        contractDto.setUrl(contract.getUrl());
                        contractDto.setForcePopup(0);
                        agreementList.add(contractDto);
                    } else {
                        boolean contractV2 = configsUtil.commonInGray(CommonGraySwitch.CONTRACT_REFORM_V2, ParameterThreadLocal.getRequestChannel(), request.getUid());

                        // 重资产查询协议列表
                        ContractListReq contractListReq = new ContractListReq();
                        contractListReq.setContractPage(ContractTypeEnum.getContractPage(ContractTypeEnum.valueOf(scene)));
                        contractListReq.setUserId(StringUtils.defaultIfBlank(request.getUserId(), ""));
                        contractListReq.setOrderNo(StringUtils.defaultIfBlank(request.getOrderNo(), ""));
                        contractListReq.setUid(StringUtils.defaultIfBlank(request.getUid(), ""));
                        contractListReq.setFromApp("api");
                        contractListReq.setLendAmount(request.getLendAmount());
                        contractListReq.setLendToken(request.getLendToken());
                        List<ContractVo> contracts;
                        if(BooleanUtils.isTrue(contractV2)){
                            contracts = contractService.getContractListV2(channel, contractListReq);
                        }else{
                            contracts = contractService.getContractList(channel, contractListReq);
                        }
                        logger.info("[获取协议] channel={} contracts={}", channel, JSONObject.toJSON(contracts));
                        if (CollectionUtils.isNotEmpty(contracts)) {
                            for (ContractVo contractVo : contracts) {
                                String url = Indicator.isTrue(contractVo.getEquityIndicator()) ? contractVo.getContractUrl() : signUrlPrefix + contractVo.getContractUrl();
                                SceneAgreeResponse.ContractDto contractDto = new SceneAgreeResponse.ContractDto();
                                contractDto.setCode(contractVo.getTemplateCode());
                                contractDto.setTitle(contractVo.getContractName());
                                contractDto.setUrl(url);
                                contractDto.setForcePopup(this.getForcePopup(contractVo.getTemplateCode(), contractForcePopup, contractDto));
                                contractDto.setContractId(contractVo.getContractId());
                                contractDto.setIds(contractVo.getIds());
                                agreementList.add(contractDto);
                            }
                        }
                    }

                }

                // 贷后协议
                if(SceneCodeEnum.isContainStep(scene)) {
                    //轻资产签章协议从bankgateway获取
                    if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name()
                            .equals(userTradBusType.getBusineType()) && "true".equals(configsUtil.getChannelcoreOnoffMap().get("contractLendLightShowOff"))) {
                        ContractReq contractReq = ContractReq.builder()
                                .bankEnum(request.getAssetBank())
                                .key(request.getOrderNo())
                                .build();
                        String contractUrl = bankGatewayProxyService.buildContractUrl(contractReq);
                        SceneAgreeResponse.ContractDto contractDto = new SceneAgreeResponse.ContractDto();
                        contractDto.setCode(null);
                        contractDto.setTitle("签章协议");
                        contractDto.setUrl(contractUrl);
                        contractDto.setForcePopup(0);
                        agreementList.add(contractDto);
                    } else {
                        if (sceneSigns == null) {
                            sceneSigns = signService.getSceneSigns(channel, request.getOrderNo());
                        }
                        logger.info("[获取协议] channel={} sceneSigns={}", channel, JSONObject.toJSON(sceneSigns));
                        List<SignUrlResponse.SignVo> signVoList = sceneSigns.get(scene);
                        if (CollectionUtils.isNotEmpty(signVoList)) {
                            for (SignUrlResponse.SignVo signVo : signVoList) {
                                SceneAgreeResponse.ContractDto contractDto = new SceneAgreeResponse.ContractDto();
                                contractDto.setCode(signVo.getTemplateCode());
                                contractDto.setTitle(signVo.getTitle());
                                contractDto.setUrl(signVo.getUrl());
                                contractDto.setForcePopup(this.getForcePopup(signVo.getTemplateCode(), contractForcePopup, contractDto));
                                agreementList.add(contractDto);
                            }
                        }
                    }

                }


                sceneAgreement.setScene(scene);
                sceneAgreement.setAgreementList(agreementList);
                sceneAgreementDto.setSceneAgreement(sceneAgreement);
                sceneAgreementDtos.add(sceneAgreementDto);
            }
        }
        sceneAgreeResponse.setSceneAgreementDtos(sceneAgreementDtos);
        return sceneAgreeResponse;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    // 协议强弹判断  0:否   1:是
    private int getForcePopup(String templateCode,List<String> contractForcePopup,SceneAgreeResponse.ContractDto contractDto){
        int forcePopup=0;
        if(CollectionUtils.isNotEmpty(contractForcePopup) && contractForcePopup.contains(templateCode)){
            forcePopup=1;
            contractDto.setPopupTime(5L);
        }
        return forcePopup;
    }

}
