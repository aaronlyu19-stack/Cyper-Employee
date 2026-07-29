package cn.caijiajia.channelcore.difference.didi.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiCreditApplyRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiCreditApplyRequest.UserInfo;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiCreditApplyResponse;
import cn.caijiajia.channelcore.difference.didi.enums.RespDidiSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "creditApply")
public class DidiCreditApplyConvert extends DidiGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private Validator validator;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiCreditApplyRequest creditApplyRequest = JSON.parseObject(obj.toString(), DidiCreditApplyRequest.class);
        ValidateUtil.validate(validator, creditApplyRequest);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		MD5Util.md5Hex(Optional.ofNullable(creditApplyRequest).map(DidiCreditApplyRequest::getUserInfo)
        				.map(UserInfo::getCardNo).orElse("")));
        /////渠道方要求幂等
        DidiCreditApplyResponse response = new DidiCreditApplyResponse();
        String channel = HttpReqContextLocal.getChannel();
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(creditApplyRequest.getApplicationId(), channel);
        if (userApplyLog != null) {
            logger.warn("滴滴重复提交授信幂等返回受理，serial：{}", creditApplyRequest.getApplicationId());
            response.setCreditId(userApplyLog.getLawId());
            response.setApplicationId(userApplyLog.getSerial());
            throw new TerminationException(response);
        }
        CreditApplyRequest applyRequest = convertCreidtApplyRequest(creditApplyRequest);
        return applyRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        DidiCreditApplyResponse response = new DidiCreditApplyResponse();
        Map<String, Object> facts = (Map<String, Object>) HttpReqContextLocal.getArgs().get("facts");
        CreditApplyRequest creditApplyRequest = FactsUtils.getFactsObj(facts,"creditApplyRequest",new TypeToken<CreditApplyRequest>() {});
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            response.setCreditId(facts.get("lawId").toString());
            response.setApplicationId(creditApplyRequest.getApplyNo());
            return response;
        } else {
            //同步拒绝码
            response.setCreditId(facts.get("lawId").toString());
            response.setApplicationId(creditApplyRequest.getApplyNo());
            response.setRefusalReasons(Lists.newArrayList(DidiCreditApplyResponse.RefusalReason.builder().code(String.valueOf(RespDidiSysCode.CREDIT_APPLY_FAIL.getCode())).message(RespDidiSysCode.CREDIT_APPLY_FAIL.getMsg()).build()));
            DidiOutDTO didiOutDTO=DidiOutDTO.failure(JSON.toJSONString(response),RespDidiSysCode.CREDIT_APPLY_FAIL.getCode(),RespDidiSysCode.CREDIT_APPLY_FAIL.getMsg());
            return didiOutDTO;
        }
    }

    private CreditApplyRequest convertCreidtApplyRequest(DidiCreditApplyRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        DidiCreditApplyRequest.UserInfo userInfo = request.getUserInfo();
        //身份证信息
        DidiCreditApplyRequest.OcrInfo ocrInfo = userInfo.getOcrInfo();
        //扩展信息
        Map<String, Object> extendInfo = request.getExtendsInfo() == null ? new HashMap<>() : request.getExtendsInfo();
        extendInfo.put("originRequest",request);
        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(userInfo.getName())
                .identificationNo(userInfo.getCardNo())
                .mobile(userInfo.getTelephone())
                .auditMobile(userInfo.getTelephone())
                /*
                 * 以下信息贷中提供
                 * */
                //.educationEnum(educations.get(basicInfo.getDegree()))
                //.marriageEnum(marryStatus.get(basicInfo.getMarriage()))
                //.companyName(basicInfo.getCompanyName())
                //.provinceForCompany(basicInfo.getCompanyProvince())
                //.cityForCompany(basicInfo.getCompanyCity())
                //.countryTownForCompany(basicInfo.getCompanyDistrict())
                //.workType(workTyps.get(supplementInfo.getOccupation()))
                //.residenceAddress(basicInfo.getHouseAddress())
                .birthDay(ocrInfo.getBirthday())
                .sex(ocrInfo.getGender())
                .build();

        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(ocrInfo.getIdNo())
                .name(ocrInfo.getName())
                .identificationAddress(ocrInfo.getAddress())
                .validDate(ocrInfo.getValidDate())
                .nation(ocrInfo.getRace())
                .issueGroup(ocrInfo.getAuthority())
                .build();
        CreditApplyRequest applyRequest = CreditApplyRequest.builder()
                //滴滴没有传递openId，实用身份证号的MD5
                .cuid(MD5Util.md5Hex(userInfo.getCardNo()))
                .applyNo(request.getApplicationId())
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
//                .faceInfoBO(faceInfoBO)
//                .contactInfoBO(contactInfoReq)
//                .deviceInfoBO(deviceInfoReq)
//                .lbsInfoBO(lbsInfoReq)
                .extendData(extendInfo)
                .build();

        return applyRequest;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        //幂等异常捕捉
        if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            return DidiOutDTO.success(JSON.toJSONString(se.getResponse()
            ));
        }
        return super.exceptionConvert(throwable);
    }

}
