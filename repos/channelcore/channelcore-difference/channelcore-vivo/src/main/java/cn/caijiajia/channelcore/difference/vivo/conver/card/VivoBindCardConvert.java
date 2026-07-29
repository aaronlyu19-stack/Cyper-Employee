package cn.caijiajia.channelcore.difference.vivo.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.card.VivoBindCardRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.card.VivoBindCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Optional;

import static cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode.BIZ_ERROR;


@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "bindCard")
public class VivoBindCardConvert extends VivoGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoBindCardRequest vivoBindCardRequest = JSONObject.parseObject(obj.toString(), VivoBindCardRequest.class);
        ValidateUtil.validate(vivoBindCardRequest);
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuidNoStatus(vivoBindCardRequest.getOpenId(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(vivoBindCardRequest.getBankMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < 60000) {
            throw new ServiceException("短信发送太快，" + (60000 - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }

        String assetBank = null;
        String assetId = null;
        //查询卡片是否和payment签约
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(vivoBindCardRequest.getOpenId(), HttpReqContextLocal.getChannel(), vivoBindCardRequest.getBankCardNo(), "PAYMENT");
        logger.info("vivo payment签约卡片为：", JSON.toJSON(bindCard));
        boolean isSign = null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());

        //借款场景
        if (StringUtils.isBlank(vivoBindCardRequest.getBizRefNo())) {
            //如果已经和payment签约，获取该用户最新的借款试算资方并用该资方发送短信
            if (isSign) {
                LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(userApply.getCuid(), HttpReqContextLocal.getChannel());
                logger.info("vivo 用户最新试算为：", JSON.toJSON(lendTrailLog));
                if(lendTrailLog==null){
                    throw new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_NOT_EXIST.getCode(),
                            ChannelBusinessErrorEnum.LEND_TRIAL_NOT_EXIST.getMsg());
                }
                assetBank = lendTrailLog.getBank();
                assetId = lendTrailLog.getAssetId();
            } else {
                //判定借款卡号是否已经和payment签约，如果没有调用payment发送短信；
                assetBank = "PAYMENT";
            }

        } else {
            //还款场景
            //如果已经和payment签约，根据借据号资方发送短信
            if (isSign) {
                LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(vivoBindCardRequest.getBizRefNo(), HttpReqContextLocal.getChannel());
                assetBank = lendOrderExt.getBank();
                assetId = lendOrderExt.getAssetId();
            } else {
                //判定还款卡号是否已经和payment签约，如果没有调用payment发送短信；
                assetBank = "PAYMENT";
            }

        }

        BindCardRequest bcr = BindCardRequest.builder()
                .bankCard(vivoBindCardRequest.getBankCardNo())
                .bankNo(vivoBindCardRequest.getOrgCode())
                .bankName(vivoBindCardRequest.getOrgName())
                .cardType(CardType.DEBIT.name())
                .idNumber(vivoBindCardRequest.getIdNo())
                .requestNo(UuidUtil.randomUUID())
                .userId(userApply.getCuid())
                .userMobile(vivoBindCardRequest.getBankMobile())
                .userName(vivoBindCardRequest.getUserName())
                .assetBank(assetBank)
                .assetId(assetId)
                .build();

        return bcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        BindCardResponse bindCardResponse = (BindCardResponse) obj;
        VivoBindCardResponse cardResponse = new VivoBindCardResponse();

        String errMsg = bindCardResponse.getReasonMsg();
        if (!RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            return VivoResponseBody.failure(BIZ_ERROR.getCode(),errMsg);
        } else {
            cardResponse.setIsBankSendDynamic(true);
            return VivoResponseBody.success(cardResponse);
        }

    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getMessage();
            if (StringUtils.equals(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(),
            		se.getErrorCode())) {
                //已经绑定的不抛出异常
//                responseBody.setBindCardFlag(1);
//                responseBody.setBindCardFlag(1);
//                out.setData(responseBody);
//                return out;
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
        	errMsg = se.getMessage();
        }
        return VivoResponseBody.failure(BIZ_ERROR.getCode(),errMsg);
    }

}
