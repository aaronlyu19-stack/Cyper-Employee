package cn.caijiajia.channelcore.difference.defaults.processor.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DeviceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.credit.CreditStrategyInBo;
import cn.caijiajia.channelcore.service.bo.credit.CreditStrategyOutBo;
import cn.caijiajia.channelcore.service.common.access.AccessExecutorService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import cn.caijiajia.channelcore.service.common.logmonitor.LogMonitorService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.LogMonitorKey;
import cn.caijiajia.channelcore.service.consts.StrategyConstants;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static cn.caijiajia.channelcore.service.consts.CommonConsts.IF_ENT_FLG;
import static cn.caijiajia.channelcore.service.consts.CommonConsts.IF_LGT_ENT_FLG;
import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;

@Component
public class DefaultAccessAuditCoreProcess extends ChannelCoreBizflowProcess{

    @Resource
    private FeatureService featureService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private LogMonitorService logMonitorService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private FlowNodeUtils flowNodeUtils;
	
	@Override
	public String getName() {
		return "defaultAccessAuditCoreProcess";
	}

	@Override
	public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        flowNodeUtils.creditAccessStart();
        Map<String, Object> facts = processContext.getFacts();
        CreditApplyRequest creditApplyRequest = request.getCreditApplyRequest();
        UserBaseInfoReq userBaseInfoReq = creditApplyRequest.getUserBaseInfoBO();
        String mobileMd5 = MD5Util.md5Hex(userBaseInfoReq.getMobile());
        String idNoMd5 = MD5Util.md5Hex(userBaseInfoReq.getIdentificationNo());
        String productId = creditApplyRequest.getApplyProduct();
        String userId = (String) facts.get("userId");
        String channel = (String) facts.get("channel");
        log.info("DefaultAccessAuditCoreProcess获取参数channel:{}-mobilemd5:{}-idNoMd5:{}", channel, mobileMd5, idNoMd5);
        JSONObject extInfo = new JSONObject();
        extInfo.put("api_appen_audit_bryc_pid",facts.get("api_appen_audit_bryc_pid"));
        extInfo.put("api_appen_audit_ppd_credit_score",facts.get("api_appen_audit_ppd_credit_score"));
        putFacts(extInfo,"api_appen_audit_nation",facts.get("api_appen_audit_nation"),channel);
        extInfo.putAll((JSONObject)featureService.getFeature(null,channel, SceneCodeEnum.FUSE_STEP.name(),null));
        putFacts(extInfo,"api_appen_audit_bryc_amark",facts.get("api_appen_audit_bryc_amark"),channel);
        extInfo.put("api_appen_audit_bryc_bmark",facts.get("api_appen_audit_bryc_bmark"));
        extInfo.put("api_appen_audit_bryc_cmark",facts.get("api_appen_audit_bryc_cmark"));
        extInfo.put("api_appen_audit_bryc_qualitymark",facts.get("api_appen_audit_bryc_qualitymark"));
        extInfo.put("api_appen_audit_bryc_level_mark",facts.get("api_appen_audit_bryc_level_mark"));
        extInfo.put("api_appen_audit_wyd_stock",facts.get("api_appen_audit_wyd_stock"));
        extInfo.put("api_appen_audit_apply_vivo_flow_type",facts.get("api_appen_audit_apply_vivo_flow_type"));
        extInfo.put("api_appen_audit_apply_vivo_export_type",facts.get("api_appen_audit_apply_vivo_export_type"));
        extInfo.put("api_appen_audit_apply_vivo_export_risk_level",facts.get("api_appen_audit_apply_vivo_export_risk_level"));
        extInfo.put("api_appen_audit_apply_vivo_blue_score_map",facts.get("api_appen_audit_apply_vivo_blue_score_map"));
        extInfo.put("api_appen_audit_yqg_userclass_mark",facts.get("api_appen_audit_yqg_userclass_mark"));
        AccessInBo accessInBo = AccessInBo.builder()
        		.accessStep(AccessStepEnum.CREDIT_APPLY).channel(channel)
        		.idNo(userBaseInfoReq.getIdentificationNo()).idNoMd5(idNoMd5)
        		.md5(idNoMd5).md5Type(Md5TypeEnum.MD5_TYPE_CERTIFICATENO)
        		.mobile(userBaseInfoReq.getMobile()).mobileMd5(mobileMd5)
        		.name(userBaseInfoReq.getName())
        		.productId(productId).userId(userId)
                .extInfo(extInfo)
                .build();
        AccessExecutorService accessExecutorService = 
				(AccessExecutorService)SpringContextHelper.getBean("accessExecutorServiceImpl",
						AccessExecutorService.class);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(accessInBo).map(AccessInBo::getMd5).orElse(""));
        // 输入项封装
        this.accessInBoHandle(creditApplyRequest,accessInBo);
        //撞库
        boolean isPass = accessExecutorService.accessRoute(accessInBo);
        JSONObject accessOutPutData=HttpReqContextLocal.getArgs().get("accessOutPutData")==null?new JSONObject():(JSONObject) HttpReqContextLocal.getArgs().get("accessOutPutData");
        // 执行进件策略
        this.fetchCreditStrategy(accessInBo, accessOutPutData);
        facts.put("md5",accessInBo.getMd5());
        facts.put("accessOutPutData", accessOutPutData);

        //if_lgt_ent_flg（指的是导给轻资产的用户是否准入） 1：准入、0:不准入
        facts.put("diversionFlag", !"1".equals(accessOutPutData.getString(IF_ENT_FLG)) && "1".equals(accessOutPutData.getString(IF_LGT_ENT_FLG)));
        return isPass;
	}

    /**
     * 进件策略
     * @param accessInBo
     * @param accessOutPutData
     */
    private void fetchCreditStrategy(AccessInBo accessInBo, JSONObject accessOutPutData){
        if (accessInBo == null || accessOutPutData == null) {
            return;
        }
        try {
            String accessHeavy = accessOutPutData.getString(IF_ENT_FLG);
            String accessLight = accessOutPutData.getString(IF_LGT_ENT_FLG);
            CreditStrategyInBo creditStrategyInBo = new CreditStrategyInBo();
            creditStrategyInBo.setChannel(accessInBo.getChannel());
            creditStrategyInBo.setHeightFlag(CommonConsts.ACCESS_ACCEPTED.equals(accessHeavy) ? StrategyConstants.ACCESS_ACCEPTED : StrategyConstants.ACCESS_DENIED);
            creditStrategyInBo.setLightFlag(CommonConsts.ACCESS_ACCEPTED.equals(accessLight) ? StrategyConstants.ACCESS_ACCEPTED : StrategyConstants.ACCESS_DENIED);
            if (accessOutPutData.containsKey(CommonConsts.ACCESS_LIGHT_LIST)) {
                creditStrategyInBo.setLightList(accessOutPutData.getJSONArray(CommonConsts.ACCESS_LIGHT_LIST).toJavaList(String.class));
            }
            CreditStrategyOutBo creditStrategyOutBo = bizFlowExeService.runCreditStrategy(accessInBo.getMd5(), UUID.randomUUID().toString(), creditStrategyInBo);
            if (creditStrategyOutBo != null) {
                accessHeavy = StrategyConstants.ACCESS_ACCEPTED.equals(creditStrategyOutBo.getHeightFlag()) ? CommonConsts.ACCESS_ACCEPTED : CommonConsts.ACCESS_DENIED;
                accessLight = StrategyConstants.ACCESS_ACCEPTED.equals(creditStrategyOutBo.getLightFlag()) ? CommonConsts.ACCESS_ACCEPTED : CommonConsts.ACCESS_DENIED;
                accessOutPutData.put(IF_ENT_FLG, accessHeavy);
                accessOutPutData.put(IF_LGT_ENT_FLG, accessLight);
                if (CommonConsts.ACCESS_DENIED.equals(accessLight)) {
                    accessOutPutData.remove(CommonConsts.ACCESS_LIGHT_LIST);
                }
                HttpReqContextLocal.getArgs().put(CommonConsts.ACCESS_OUTPUT_DATA, accessOutPutData);
            }
        } catch (Exception e) {
            log.error("fetchCreditStrategy error", e);
            logMonitorService.logMonitor(LogMonitorKey.FETCH_CREDIT_STRATEGY_ERROR);
        }
    }
	
	@Override
	public ChannelBusinessErrorEnum defaultResponseResult() {
		return ChannelBusinessErrorEnum.ACCESS_USER_EXIST;
	}


	private void accessInBoHandle(CreditApplyRequest creditApplyRequest,AccessInBo accessInBo){
        try {
            // 身份证有效期
            IdentificationInfoReq identificationInfoBO=creditApplyRequest.getIdentificationInfoBO();
            String idCardStartDate="";
            String idCardEndDate="";
            if(identificationInfoBO!=null){
                String validDate=identificationInfoBO.getValidDate();
                idCardStartDate=this.getIdCardDate(validDate).get("idCardStartDate");
                idCardEndDate=this.getIdCardDate(validDate).get("idCardEndDate");
            }
            accessInBo.getExtInfo().put("idCardStartDate",StringUtils.defaultIfBlank(idCardStartDate, ""));
            accessInBo.getExtInfo().put("idCardEndDate",StringUtils.defaultIfBlank(idCardEndDate, ""));

            //(百融)二级渠道
            Map<String, Object> extendData=creditApplyRequest.getExtendData();
            Object agentId="";
            Object agentName="";
            if(extendData!=null){
                agentId=extendData.get("agentId")==null?"":extendData.get("agentId");
                agentName=extendData.get("agentName")==null?"":extendData.get("agentName");
            }
            putFacts(accessInBo.getExtInfo(),"agentId",agentId,creditApplyRequest.getChannel());
            accessInBo.getExtInfo().put("agentName",agentName);

            //用户信息（婚姻/学历）
            UserBaseInfoReq userBaseInfoBO=creditApplyRequest.getUserBaseInfoBO();
            String education="";
            String marriage="";
            if(userBaseInfoBO!=null){
                education=userBaseInfoBO.getEducationEnum()==null?"":userBaseInfoBO.getEducationEnum().name();
                marriage=userBaseInfoBO.getMarriageEnum()==null?"":userBaseInfoBO.getMarriageEnum().name();
            }
            putFacts(accessInBo.getExtInfo(),"education",education,creditApplyRequest.getChannel());
            putFacts(accessInBo.getExtInfo(),"marriage",marriage,creditApplyRequest.getChannel());

            //设备信息
            DeviceInfoReq deviceInfoBO=creditApplyRequest.getDeviceInfoBO();
            String mobileBrand="";
            String mobileModel="";
            if(deviceInfoBO!=null){
                mobileBrand=StringUtils.defaultIfBlank(deviceInfoBO.getBrand(),"");
                mobileModel=StringUtils.defaultIfBlank(deviceInfoBO.getModel(),"");
            }
            putFacts(accessInBo.getExtInfo(),"mobileBrand",mobileBrand,creditApplyRequest.getChannel());
            putFacts(accessInBo.getExtInfo(),"mobileModel",mobileModel,creditApplyRequest.getChannel());
        } catch (Exception e) {
            log.error("撞库输入项封装异常",e);
        }
    }

    //获取身份证有效期
    private Map<String,String> getIdCardDate(String validDate){
        Map<String,String> validDateMap=new HashMap();
        try {
            if(StringUtils.isEmpty(validDate) || validDate.split("-").length!=2){
                log.warn("无效的身份证有效期.validDate={}",validDate);
                return validDateMap;
            }
            String[] validDateArr=validDate.split("-");
            validDateMap.put("idCardStartDate", DateUtil.getForMatDate(validDateArr[0],SECOND_DATE_FORMAT));
            validDateMap.put("idCardEndDate",DateUtil.getForMatDate(validDateArr[1],SECOND_DATE_FORMAT));
        } catch (Exception e) {
            log.warn("未获取身份证有效期.validDate={}",validDate);
        }
        return validDateMap;
    }

    private void putFacts(JSONObject json,String key,Object value,String channel){
        if(configsUtil.isOffLineInput(key) && configsUtil.commonInGray(CommonGraySwitch.OFFLINE_INPUT,channel,null)){
            return;
        }
        json.put(key,value);
    }

}
