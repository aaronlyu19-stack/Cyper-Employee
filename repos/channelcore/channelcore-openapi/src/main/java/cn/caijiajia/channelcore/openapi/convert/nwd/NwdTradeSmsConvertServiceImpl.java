package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdSigningCardStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBindCardResponse;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



/**
 * <pre>
 * 你我贷借款二次绑卡
 * </pre>
 *
 * @author wangtaotao
 */
@Service
public class NwdTradeSmsConvertServiceImpl extends NwdBaseConvertService<NwdBindCardResponse> implements IConvertService {

    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Override
    public String scene() {
        return RouteKey.TRADE_SMS;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        BindCardRequest bindCardRequest = (BindCardRequest) requestBody;


        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(bindCardRequest.getApplyNo(), channel);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamCheckException("用户未授信"));

        // 获取用户最新试算记录获取资方
        LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(userApply.getCuid(), channel);
        PreconditionUtil.checkArgument(lendTrailLog != null, () -> new ParamCheckException("未找到借款试算记录"));

        this.checkCardSign(userApply.getCuid(), bindCardRequest.getBankCard(), lendTrailLog.getBank());

        BindCard paymentBindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(userApply.getCuid(), channel, bindCardRequest.getBankCard(), CommonConsts.PAYMENT_BIND_CARD);
        PreconditionUtil.checkArgument(paymentBindCard != null && CardSignStatusEnum.Y.name().equals(paymentBindCard.getSignStatus()), () -> new BizException(ChannelBusinessErrorEnum.CARD_NOT_SIGN));

        bindCardRequest.setUserId(userApply.getCuid());
        bindCardRequest.setCardType(CardType.DEBIT.name());
        bindCardRequest.setBankNo(paymentBindCard.getBankCode());
        bindCardRequest.setBankName(paymentBindCard.getBankName());
        bindCardRequest.setAssetBank(lendTrailLog.getBank());
        bindCardRequest.setAssetId(lendTrailLog.getAssetId());
        bindCardRequest.setScene("LEND");
        bindCardRequest.setCheckVcodeInterval(false);
        return bindCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    private boolean checkCardSign(String openId, String bankCard, String assetBank) {
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(openId, HttpReqContextLocal.getChannel(), bankCard, assetBank);

        PreconditionUtil.checkArgument(bindCard == null || CardSignStatusEnum.N.name().equals(bindCard.getSignStatus()), () -> new BizException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN));
        //验证码发送间隔校验
        if (bindCard != null && !StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus())
                && (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime()) < 60000) {
            throw new ServiceException("短信发送太快，" + (60000 - (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        return true;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ParamCheckException) {
            ParamCheckException ex = (ParamCheckException) throwable;
            return super.error(NwdResCode.PARAM_ERROR, ex.getErrorMessage());
        }
        String errorMessage = super.exceptionMsgConvert(throwable, NwdSigningCardStatus.TRADE_BIND_CARD_ERROR.getMsg());
        if (StringUtils.isNotBlank(errorMessage)) {
            return super.success(NwdBindCardResponse.builder()
                    .status(NwdSigningCardStatus.TRADE_BIND_CARD_ERROR.getCode())
                    .desc(errorMessage)
                    .build());
        }
        return null;
    }
}
