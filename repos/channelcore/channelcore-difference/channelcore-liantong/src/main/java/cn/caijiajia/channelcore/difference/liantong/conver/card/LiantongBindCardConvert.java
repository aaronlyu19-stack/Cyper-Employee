package cn.caijiajia.channelcore.difference.liantong.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.card.LiantongBindCardRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.card.LiantongBindCardResponse;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Optional;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.*;


@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "bindCard")
public class LiantongBindCardConvert extends LiantongGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongBindCardRequest liantongBindCardRequest = JSONObject.parseObject(obj.toString(), LiantongBindCardRequest.class);
        ValidateUtil.validate(liantongBindCardRequest);

        LiantongInDTO liantongInDTO=(LiantongInDTO)HttpReqContextLocal.get().getRequest();
        //查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(liantongInDTO.getUserNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(liantongBindCardRequest.getBankMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < 60000) {
            throw new ServiceException("短信发送太快，" + (60000 - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        //用户姓名
        UserInfo userInfo=userInfoWrapMapper.queryByUidAndChannel(userApply.getUid(),LiantongSystemConstant.RouteName_Code);
        if(userInfo==null || StringUtils.isEmpty(userInfo.getName())){
            throw new ServiceException(USER_NOT_EXIST);
        }

        //身份证号
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(userApply.getUid(),LiantongSystemConstant.RouteName_Code);
        if(userApplyLog==null || StringUtils.isEmpty(userApplyLog.getApplyInfo())){
            throw new ServiceException(CREDIT_NOT_EXIST);
        }
        CreditApplyRequest creditApplyRequest=JSONObject.parseObject(userApplyLog.getApplyInfo(),CreditApplyRequest.class);
        if(null ==creditApplyRequest
                || null==creditApplyRequest.getIdentificationInfoBO()
                || StringUtils.isEmpty(creditApplyRequest.getIdentificationInfoBO().getIdentificationNo())){
            throw new ServiceException(CREDIT_INFO_MISS);
        }
        String idNumber=creditApplyRequest.getIdentificationInfoBO().getIdentificationNo();
        if(StringUtils.isEmpty(idNumber)){
            throw new ServiceException(CREDIT_INFO_MISS);
        }

        return BindCardRequest.builder()
                .requestNo(UuidUtil.randomUUID())
                .cardType(CardType.DEBIT.name())
                .bankCard(liantongBindCardRequest.getBankCard())
                .userMobile(liantongBindCardRequest.getBankMobile())
                .userId(userApply.getCuid())
                .userName(userInfo.getName())
                .idNumber(idNumber)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        BindCardResponse bindCardResponse = (BindCardResponse) obj;
        logger.info("WYD bindCard bindCardResponse={}",JSONObject.toJSON(obj));
        LiantongBindCardResponse cardResponse = new LiantongBindCardResponse();
        if (!RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            if(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(bindCardResponse.getReasonCode())){
                // 当type=2绑卡，并且该卡已经在合作方绑定（用户名、身份证号、银行卡号、银行预留手机号等相同），
                // 则返回异常码code:CL30CARD01 , msg:该银行卡已存在
                return LiantongOutDTO.failure(null,"CL30CARD01","该银行卡已存在");
            }
            return LiantongOutDTO.failure(null, RespLiantongSysCode.FAIL.getCode(),bindCardResponse.getReasonMsg());
        } else {
            cardResponse.setVerifyBizNo(bindCardResponse.getSeqNo());
            return LiantongOutDTO.success(JSONObject.toJSONString(cardResponse));
        }
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (StringUtils.equals(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(),
            		se.getErrorCode())) {
                // 当type=2绑卡，并且该卡已经在合作方绑定（用户名、身份证号、银行卡号、银行预留手机号等相同），
                // 则返回异常码code:CL30CARD01 , msg:该银行卡已存在
                return LiantongOutDTO.failure(null,"CL30CARD01","该银行卡已存在");
            }
        }
        return LiantongOutDTO.failure(null);
    }

}
