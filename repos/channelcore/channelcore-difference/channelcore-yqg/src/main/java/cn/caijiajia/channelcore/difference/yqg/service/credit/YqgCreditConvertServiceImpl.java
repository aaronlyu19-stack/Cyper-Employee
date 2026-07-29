package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgConstants;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.constants.credit.Education;
import cn.caijiajia.channelcore.difference.yqg.constants.credit.Marriage;
import cn.caijiajia.channelcore.difference.yqg.constants.credit.RelationShip;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgCreditResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ContactInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.THIRD_DATE_FORMAT;

/**
 * <pre>
 * 洋钱罐用户进件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgCreditConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return YqgMethods.CREDIT_APPLY.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        if (req != null && JSONUtil.isJson(req.toString())) {
            CreditApplyRequest creditApplyRequest = (CreditApplyRequest) requestBody;
            final UserBaseInfoReq userBaseInfoBO = creditApplyRequest.getUserBaseInfoBO();
            final ContactInfoReq contactInfoBO = creditApplyRequest.getContactInfoBO();
            final IdentificationInfoReq identificationInfoBO = creditApplyRequest.getIdentificationInfoBO();
            // 学历
            final Object userEducation = JSONPath.read(req.toString(), "$.data.apply_info.user_education");
            if (userEducation != null && userBaseInfoBO != null) {
                final Education education = Education.valueFrom((Integer) userEducation);
                userBaseInfoBO.setEducationEnum(education.getEducationEnum());
            }
            // 婚姻
            final Object maritalStatus = JSONPath.read(req.toString(), "$.data.apply_info.option_info.marital_status");
            if (maritalStatus != null && userBaseInfoBO != null) {
                final Marriage marriage = Marriage.valueFrom((String) maritalStatus);
                userBaseInfoBO.setMarriageEnum(marriage.getApplyMarriageEnum());
            } else {
                Optional.ofNullable(userBaseInfoBO).ifPresent(bo -> bo.setMarriageEnum(ApplyMarriageEnum.OTHERS));
            }
            // 联系人类型1
            final Object relationship1 = JSONPath.read(req.toString(), "$.data.apply_info.immediate_contact.relationship");
            if (relationship1 != null && contactInfoBO != null) {
                final RelationShip relationShip = RelationShip.valueFrom((String) relationship1);
                contactInfoBO.setContactRelFst(relationShip.getRelation());
            }
            // 联系人类型2
            final Object relationship2 = JSONPath.read(req.toString(), "$.data.apply_info.second_immediate_contact.relationship");
            if (relationship2 != null && contactInfoBO != null) {
                final RelationShip relationShip = RelationShip.valueFrom((String) relationship2);
                contactInfoBO.setContactRelSec(relationShip.getRelation());
            }
            // 身份证有效期
            final Object issue = JSONPath.read(req.toString(), "$.data.id_info.issue_date");
            final Object expire = JSONPath.read(req.toString(), "$.data.id_info.expire_date");
            if (issue != null && expire != null && identificationInfoBO != null) {
                final Date issueDate = new Date();
                if (issue instanceof Long) {
                    issueDate.setTime((Long) issue);
                }
                String endTime = "2099.12.31";
                if (expire instanceof Long) {
                    final Date expireDate = new Date();
                    expireDate.setTime((Long) expire);
                    endTime = DateUtil.formatDate(expireDate, THIRD_DATE_FORMAT);
                }
                identificationInfoBO.setValidDate(DateUtil.formatDate(issueDate, THIRD_DATE_FORMAT) + "-" + endTime);
            }

            // 来源标识
            Integer sourceChannel = JSONPath.read(req.toString(), "$.data.apply_info.source_channel",Integer.class);
            JSONObject channelParams = creditApplyRequest.getChannelParams();
            if(Objects.isNull(channelParams)){
                channelParams = new JSONObject();
            }
            channelParams.put(YqgConstants.API_APPEN_AUDIT_YQG_USERCLASS_MARK,sourceChannel);
            creditApplyRequest.setChannelParams(channelParams);
            return creditApplyRequest;
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) request;
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return YqgCreditResponse.builder().agencyCreditNo(creditApplyRequest.getLawId()).build();
        }
        return YqgResponse.builder().code(YqgResponseEnum.CREDIT_APPLY_REJECT.getCode()).message(responseBody.getReasonMsg()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
