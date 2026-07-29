package cn.caijiajia.channelcore.difference.yqg.service.card;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.constants.card.BindCardScene;
import cn.caijiajia.channelcore.difference.yqg.constants.card.CardType;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.card.YqgBindCardResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 洋钱罐绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgBindCardConvertServiceImpl implements IConvertService {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String scene() {
        return YqgMethods.BIND_CARD.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        BindCardRequest bindCardRequest = (BindCardRequest) requestBody;
        // 银行卡类型
        final Object cardType = JSONPath.read(req.toString(), "$.data.card_type");
        if (cardType == null || CardType.CREDIT_CARD.getCode().equals(cardType)) {
            throw new ParamCheckException("不支持的银行卡类型");
        }
        // 场景
        final Object scene = JSONPath.read(req.toString(), "$.data.scene");
        if (scene == null) {
            throw new ParamCheckException("绑卡场景不能为空");
        }
        final BindCardScene bindCardScene = BindCardScene.valueFrom((Integer) scene);
        if (bindCardScene == null) {
            throw new ParamCheckException("不支持的绑卡场景");
        }
        // 绑卡流水号
        bindCardRequest.setRequestNo(UuidUtil.uuid());

        // 检查是否已签约PAYMENT
        final String openId = bindCardRequest.getUserId();
        final String bankCard = bindCardRequest.getBankCard();
        boolean signPayment = this.checkCardSign(openId, bankCard);
        // 检查是否已签约
        if (signPayment) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(), ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getMsg());
        }
        bindCardRequest.setCheckVcodeInterval(false);
        return bindCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        BindCardResponse bindCardResponse = (BindCardResponse) responseBody;

        if (RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            return YqgBindCardResponse.builder()
                    .codeVerifyNo(bindCardResponse.getSeqNo())
                    .build();
        }
        String reasonCode = bindCardResponse.getReasonCode();
        // 系统异常
        if (ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode().equals(reasonCode)) {
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR);
        }
        // 验卡失败
        if (ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode().equals(reasonCode)) {
            return YqgResponse.builder().code(YqgResponseEnum.CARD_VALID_ERROR.getCode()).message(responseBody.getReasonMsg()).build();
        }
        throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(errorCode)) {
                return new YqgBindCardResponse();
            }
        }
        return null;
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }

    private boolean checkCardSign(String openId, String bankCard) {
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(openId, HttpReqContextLocal.getChannel(), bankCard, CommonConsts.PAYMENT_BIND_CARD);
        //验证码发送间隔校验
        if (bindCard != null && !StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus())
                && (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamCheckException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        return null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
    }
}
