package cn.caijiajia.channelcore.difference.bairong.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongBindCardStage;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.card.BaiRongBindCardRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.card.BaiRongBindCardResponse;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.difference.bairong.service.BairongCreditQueryService;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;


import javax.annotation.Resource;

import static cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant.BIND_CARD_V2_AGENTID_LIST;


@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "bindCard")
public class BaiRongBindCardConvert extends BairongGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private BairongCreditQueryService bairongCreditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        BaiRongBindCardRequest baiRongBindCardRequest = JSONObject.parseObject(obj.toString(), BaiRongBindCardRequest.class);
        ValidateUtil.validate(baiRongBindCardRequest);
        //查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(baiRongBindCardRequest.getApplyId(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        // 埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());

        final String cuid = userApply.getCuid();
        final String bankCardNum = baiRongBindCardRequest.getBankCardNum();
        // 检查是否已签约PAYMENT
        boolean signPayment = this.checkCardSign(cuid, bankCardNum, CommonConsts.PAYMENT_BIND_CARD);
        boolean signAsset = true;
        // 获取百融二级渠道
        final Integer agentId = bairongCreditQueryService.queryAgentIdByLawId(userApply.getLawid());
        JSONObject channelParam = configsUtil.getChannelParam(BairongSystemConstant.RouteName_Code);
        if (agentId != null
                && channelParam.containsKey(BIND_CARD_V2_AGENTID_LIST)
                && channelParam.getJSONArray(BIND_CARD_V2_AGENTID_LIST).contains(agentId)) {
            signAsset = false;
        }
        // 还款二次绑卡
        final Integer stage = baiRongBindCardRequest.getStage();
        if (BairongBindCardStage.REPAY.getStage().equals(stage)) {
            signAsset = false;
        }
        // 二次绑卡
        String assetBank = null;
        String assetId = null;
        if (signPayment && !signAsset) {
            signAsset = true;
            if (stage == null || BairongBindCardStage.LEND.getStage().equals(stage)) {
                // 借款二次绑卡
                LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(cuid, HttpReqContextLocal.getChannel());
                if (lendTrailLog != null) {
                    assetBank = lendTrailLog.getBank();
                    assetId = lendTrailLog.getAssetId();
                    signAsset = this.checkCardSign(cuid, bankCardNum, assetBank);
                }
            }
            if (BairongBindCardStage.REPAY.getStage().equals(stage)) {
                // 还款二次绑卡
                final RepayTrailLog repayTrailLog = repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(cuid, HttpReqContextLocal.getChannel());
                if (repayTrailLog != null) {
                    assetBank = repayTrailLog.getBank();
                    assetId = repayTrailLog.getAssetId();
                    signAsset = this.checkCardSign(cuid, bankCardNum, assetBank);
                }
            }
        }

        // 检查是否已签约
        if (signPayment && signAsset) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(), ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getMsg());
        }

        return BindCardRequest.builder()
                .bankCard(bankCardNum)
                .cardType(CardType.DEBIT.name())
                .idNumber(baiRongBindCardRequest.getCid())
                .requestNo(UuidUtil.randomUUID())
                .userId(cuid)
                .userMobile(baiRongBindCardRequest.getPhone())
                .userName(baiRongBindCardRequest.getName())
                .assetBank(assetBank)
                .assetId(assetId)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        BindCardResponse bindCardResponse = (BindCardResponse) obj;
        logger.info("BRYC bindCard bindCardResponse={}",JSONObject.toJSON(obj));
        BaiRongBindCardResponse cardResponse = new BaiRongBindCardResponse();
        if (!RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            cardResponse.setStatus(RespBairongSysCode.BIND_CARD_STATUS_FAILURED.getCode());
            cardResponse.setRemark(bindCardResponse.getReasonMsg());
            return BairongOutDTO.success(JSONObject.toJSONString(cardResponse));
        } else {
            cardResponse.setStatus(RespBairongSysCode.BIND_CARD_STATUS_SEND_SUCCESS.getCode());
            return BairongOutDTO.success(JSONObject.toJSONString(cardResponse));
        }

    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getMessage();
            if (StringUtils.equals(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(), se.getErrorCode())) {
                BaiRongBindCardResponse cardResponse = new BaiRongBindCardResponse();
                cardResponse.setStatus(RespBairongSysCode.BIND_CARD_STATUS_SUCCESS.getCode());
                cardResponse.setRemark(RespBairongSysCode.BIND_CARD_STATUS_SUCCESS.getMsg());
                return BairongOutDTO.success(JSONObject.toJSONString(cardResponse));
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
        	errMsg = se.getMessage();
        }
        return BairongOutDTO.failure(null,RespBairongSysCode.ERROR_API.getCode(),errMsg);
    }

    private boolean checkCardSign(String openId, String bankCard, String assetBank) {
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(openId, HttpReqContextLocal.getChannel(), bankCard,assetBank);
        //验证码发送间隔校验
        if (bindCard != null && !StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus())
                && (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime()) < 60000) {
            throw new ServiceException("短信发送太快，" + (60000 - (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        return null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
    }

}
