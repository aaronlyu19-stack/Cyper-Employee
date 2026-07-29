package cn.caijiajia.channelcore.difference.zhongan.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganBindCardRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganBindCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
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
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Optional;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_NOT_EXIST;
import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.USER_NOT_EXIST;


@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "bindCard")
public class ZhonganBindCardConvert extends ZhonganGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganBindCardRequest zhonganBindCardRequest = JSONObject.parseObject(obj.toString(), ZhonganBindCardRequest.class);
        ValidateUtil.validate(zhonganBindCardRequest);
        HttpReqContextLocal.getArgs().put("zhonganBindCardRequest",zhonganBindCardRequest);
        //查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(zhonganBindCardRequest.getThirdUserNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(zhonganBindCardRequest.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < 60000) {
            throw new ServiceException("短信发送太快，" + (60000 - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        //用户姓名
        UserInfo userInfo = userInfoWrapMapper.queryByUidAndChannel(userApply.getUid(), ZhonganSystemConstant.RouteName_Code);
        if (userInfo == null || StringUtils.isEmpty(userInfo.getName())) {
            throw new ServiceException(USER_NOT_EXIST);
        }

        String assetId = null;
        String lendOrderAssetBank;
        if(StringUtils.isNotEmpty(zhonganBindCardRequest.getLoanOuterNo())){
            LendOrderExt lendOrderExt=lendOrderExtWrapMapper.queryExtBySerialAndChannel(zhonganBindCardRequest.getLoanOuterNo(),ZhonganSystemConstant.RouteName_Code);
            lendOrderAssetBank=lendOrderExt.getBank();
            assetId = lendOrderExt.getAssetId();
        }else {
            //借款前调用这个接口判断是否需要重新签约发送借款短信，所以只取该用户最后一次试算资方且签约的卡片
            LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(userApply.getCuid(), HttpReqContextLocal.getChannel());
            lendOrderAssetBank=lendTrailLog != null ? lendTrailLog.getBank() : null;
            assetId = lendTrailLog != null ? lendTrailLog.getAssetId() : null;
        }

        return BindCardRequest.builder()
                .requestNo(zhonganBindCardRequest.getOuterOtpApplyNo())
                .cardType(CardType.DEBIT.name())
                .bankCard(zhonganBindCardRequest.getCardNo())
                .userMobile(zhonganBindCardRequest.getMobile())
                .userId(zhonganBindCardRequest.getThirdUserNo())
                .userName(zhonganBindCardRequest.getName())
                .idNumber(zhonganBindCardRequest.getCertiNo())
                .bankNo(zhonganBindCardRequest.getBankCode())
                .bankName(zhonganBindCardRequest.getBankName())
                .assetBank(lendOrderAssetBank)
                .assetId(assetId)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        BindCardResponse bindCardResponse = (BindCardResponse) obj;
        logger.info("ZAXD bindCard bindCardResponse={}", JSONObject.toJSONString(obj));
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        ZhonganBindCardResponse cardResponse = new ZhonganBindCardResponse();
        zhonganResponseBody.setResult(cardResponse);
        ZhonganBindCardRequest zhonganBindCardRequest=(ZhonganBindCardRequest) HttpReqContextLocal.getArgs().get("zhonganBindCardRequest");
        cardResponse.setOuterOtpApplyNo(zhonganBindCardRequest.getOuterOtpApplyNo());
        if (!RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            cardResponse.setStatus("2");
            cardResponse.setResultMsg(bindCardResponse.getReasonMsg());
            //轻资产二次发送验证码失败，提示用户重试
            if(ChannelBusinessErrorEnum.VCODE_NOT_NEED_REPEAT_SEND.getCode().equals(bindCardResponse.getReasonCode())){
                cardResponse.setResultMsg("网络请求异常，请重试");
            }
            return zhonganResponseBody;
        } else {
            cardResponse.setStatus("1");
            return zhonganResponseBody;
        }
    }

}
