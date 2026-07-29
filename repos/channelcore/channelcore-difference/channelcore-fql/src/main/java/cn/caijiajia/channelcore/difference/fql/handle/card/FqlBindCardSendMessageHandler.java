package cn.caijiajia.channelcore.difference.fql.handle.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardSendMessageRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardSendMessageResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IBindCardHandlerService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "bindCardSendMessage", describe = "【接口】绑卡短信发送")
public class FqlBindCardSendMessageHandler extends AbsRestFulHandlerService<FqlBindCardSendMessageRequest, FqlBindCardSendMessageResponse> {

    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private IBindCardHandlerService bindCardHandlerService;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;
    private static final String CARD_NO="cardNo";
    private static final String FAIL_REASON="未查询鉴权方式";


    @Override
    public void verifyParameter(FqlBindCardSendMessageRequest request) throws BizException {
        return;
    }

    @Override
    public FqlBindCardSendMessageResponse handle(FqlBindCardSendMessageRequest fqlBindCardRequest) throws ServiceException {
        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(fqlBindCardRequest.getOpenId(), SystemConstant.FQL_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("openId Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());

        String openId = fqlBindCardRequest.getOpenId();
        String cardNo = null;
        String assetBank = null;
        String assetId = null;
        if (1 == fqlBindCardRequest.getScene()) {
            LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(fqlBindCardRequest.getOpenId(), FQL_ROUTENAME);

            if (Objects.isNull(lendTrailLog)) {
                return FqlBindCardSendMessageResponse.builder().sendState(0).reason(FAIL_REASON).build();
            }
            assetBank = lendTrailLog.getBank();
            assetId = lendTrailLog.getAssetId();
            if (StringUtils.isBlank(lendTrailLog.getExtInfo())) {
                return FqlBindCardSendMessageResponse.builder().sendState(0).reason(FAIL_REASON).build();
            }
            JSONObject jsonObject = JSON.parseObject(lendTrailLog.getExtInfo());
            if (!jsonObject.containsKey(CARD_NO) || StringUtils.isBlank(jsonObject.getString(CARD_NO))) {
                return FqlBindCardSendMessageResponse.builder().sendState(0).reason(FAIL_REASON).build();

            }
            cardNo = jsonObject.getString(CARD_NO);
        } else {
            RepayTrailLog repayTrailLog = repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(fqlBindCardRequest.getOpenId(), FQL_ROUTENAME);
            if (Objects.isNull(repayTrailLog)) {
                return FqlBindCardSendMessageResponse.builder().sendState(0).reason(FAIL_REASON).build();
            }
            cardNo = repayTrailLog.getBankCardNo();
            LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(repayTrailLog.getOrderNo());
            if (Objects.isNull(lendOrderExt)) {
                return FqlBindCardSendMessageResponse.builder().sendState(0).reason("还款对应的借款单无数据").build();
            }
            assetBank = lendOrderExt.getBank();
            assetId = lendOrderExt.getAssetId();
        }

        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(openId, FQL_ROUTENAME, cardNo);
        if(Objects.isNull(bindCard)){
            return FqlBindCardSendMessageResponse.builder().sendState(0).reason("卡信息未绑定").build();
        }

        //验证码发送间隔校验
        this.checkCardSign(openId, cardNo, assetBank);

        BindCardRequest bindCardRequest = BindCardRequest.builder()
                .bankCard(cardNo)
                .bankNo(bindCard.getBankCode())
                .cardType(CardType.DEBIT.name())
                .idNumber(bindCard.getIdNo())
                .requestNo(String.valueOf(new Date().getTime()))
                .userId(openId)
                .userMobile(bindCard.getMobile())
                .userName(bindCard.getName())
                .bankName(bindCard.getBankName())
                .assetBank(assetBank)
                .assetId(assetId)
                .build();
        BindCardResponse bindCardResponse = bindCardHandlerService.handle(bindCardRequest);

        if (RespChannelCoreCode.isSuccess(bindCardResponse.getResult())) {
            return FqlBindCardSendMessageResponse.builder()
                    .sendState(1)
                    .token(bindCardRequest.getRequestNo())
                    .codeNum(6)
                    .build();
        }else{
            return FqlBindCardSendMessageResponse.builder()
                    .sendState(0)
                    .reason(bindCardResponse.getReasonCode())
                    .build();
        }
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    private boolean checkCardSign(String openId, String bankCard, String assetBank) {
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(openId, HttpReqContextLocal.getChannel(), bankCard,assetBank);
        //验证码发送间隔校验
        if (bindCard != null && !StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus())
                && (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamConvertException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        return null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
    }
}
