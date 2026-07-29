package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.xykd.SmsScene;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 小赢卡贷绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service("xykdTradeSmsConvertServiceImpl")
public class TradeSmsConvertServiceImpl extends BindCardConvertServiceImpl implements IConvertService {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;
    @Autowired
    private ILendBasicService lendBasicService;

    @Override
    public String scene() {
        return RouteKey.TRADE_SMS;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        BindCardRequest bindCardRequest = (BindCardRequest) requestBody;
        final String openId = bindCardRequest.getUserId();
        final String channel = ParameterThreadLocal.getRequestChannel();
        // 借款提现订单号
        final Object loanOrderId = JSONPath.read(req.toString(), "$.content.loanOrderId");
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(loanOrderId), () -> new ParamCheckException("loanOrderId不能为空"));
        // 短信发送场景
        final Object smsScene = JSONPath.read(req.toString(), "$.content.smsScene");
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(smsScene), () -> new ParamCheckException("smsScene不能为空"));
        final SmsScene scene = SmsScene.valueFrom((String) smsScene);
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(scene), () -> new ParamCheckException("smsScene非法"));

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, channel);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamCheckException("用户未授信"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());

        // 二次绑卡
        String bankCardNo = null;
        String assetBank = null;
        String assetId = null;
        // 借款二次绑卡
        if (SmsScene.VERIFY.equals(scene)) {
            // 获取卡号
            final Object bankCardId = JSONPath.read(req.toString(), "$.content.bankCardId");
            PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(bankCardId), () -> new ParamCheckException("bankCardId不能为空"));
            final BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardId(openId, channel, (String) bankCardId);
            PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(bindCard), () -> new ParamCheckException("bankCardId非法"));
            bankCardNo = bindCard.getBankCardNo();
            // 获取用户最新试算记录获取资方
            LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(openId, HttpReqContextLocal.getChannel());
            PreconditionUtil.checkArgument(lendTrailLog != null && lendTrailLog.getCuid().equals(openId), () -> new ParamCheckException("xyUserId非法"));
            assetBank = lendTrailLog.getBank();
            assetId = lendTrailLog.getAssetId();
            this.checkCardSign(openId, bankCardNo, assetBank);
        }
        // 还款二次绑卡
        if (SmsScene.REPAY.equals(scene)) {
            // 获取用户最新绑定payment的卡
            final BindCard bindCard = bindCardWrapMapper.querySignPaymentByCuidAndChannel(openId, channel);
            PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(bindCard), () -> new ParamCheckException("xyUserId非法"));
            bankCardNo = bindCard.getBankCardNo();
            // 获取用户最新试算记录获取资方
            RepayTrailLog repayTrailLog = repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(openId, HttpReqContextLocal.getChannel());
            PreconditionUtil.checkArgument(repayTrailLog != null && repayTrailLog.getCuid().equals(openId), () -> new ParamCheckException("xyUserId非法"));
            assetBank = repayTrailLog.getBank();
            assetId = repayTrailLog.getAssetId();
            this.checkCardSign(openId, bankCardNo, assetBank);
        }

        if (SmsScene.REPAY_CONFIRM.equals(scene) || SmsScene.REPAY_CHANGE.equals(scene)) {

            String bankCardId = (String) JSONPath.read(req.toString(), "$.content.bankCardId");
            PreconditionUtil.checkArgument(null != bankCardId, () -> new ParamCheckException("bankCardId不能为空"));
            BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardId(openId, channel, bankCardId);
            PreconditionUtil.checkArgument(null != bindCard, () -> new ParamCheckException("bankCardId非法"));
            LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel((String) loanOrderId, channel);
            PreconditionUtil.checkArgument(null != lendOrderExt, () -> new ParamCheckException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg()));

            assetBank = lendOrderExt.getBank();
            assetId = lendOrderExt.getAssetId();
            bankCardNo = bindCard.getBankCardNo();
            this.checkCardSign(openId, bankCardNo, assetBank);
        }

        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(bankCardNo), () -> new ParamCheckException("bankCardId非法"));
        final BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(openId, channel, bankCardNo);

        bindCardRequest.setBankCard(bankCardNo);
        bindCardRequest.setUserName(bindCard.getName());
        bindCardRequest.setIdNumber(bindCard.getIdNo());
        bindCardRequest.setUserMobile(bindCard.getMobile());
        bindCardRequest.setCardType(CardType.DEBIT.name());
        bindCardRequest.setBankNo(bindCard.getBankCode());
        bindCardRequest.setBankName(bindCard.getBankName());
        bindCardRequest.setAssetBank(assetBank);
        bindCardRequest.setAssetId(assetId);
        bindCardRequest.setCheckVcodeInterval(false);
        return bindCardRequest;
    }

    private boolean checkCardSign(String openId, String bankCard, String assetBank) {
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(openId, HttpReqContextLocal.getChannel(), bankCard, assetBank);
        //验证码发送间隔校验
        if (bindCard != null && !StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus())
                && (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamCheckException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        return null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
    }

}
