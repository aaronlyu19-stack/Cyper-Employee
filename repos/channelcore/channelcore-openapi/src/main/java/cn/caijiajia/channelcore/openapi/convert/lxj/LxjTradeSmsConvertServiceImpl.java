package cn.caijiajia.channelcore.openapi.convert.lxj;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.lxj.SmsScene;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 乐享借发送交易短信
 * </pre>
 */
@Service
public class LxjTradeSmsConvertServiceImpl implements IConvertService {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Resource
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Resource
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;

    @Override
    public String scene() {
        return RouteKey.TRADE_SMS;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        BindCardRequest bindCardRequest = (BindCardRequest) requestBody;
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);

        // 短信发送场景
        String smsScene = JSONPath.read(req.toString(), "$.content.scene",String.class);
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(smsScene), () -> new ParamCheckException("smsScene不能为空"));
        final SmsScene scene = SmsScene.valueFrom(smsScene);
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(scene), () -> new ParamCheckException("smsScene非法"));

        String bizNo = JSONPath.read(req.toString(), "$.content.bizNo",String.class);
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(bizNo), () -> new ParamCheckException("业务编号不能为空"));

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(bindCardRequest.getUserId(), channel);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamCheckException("用户未授信"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());

        // 二次绑卡
        String bankCardNo = null;
        String assetBank = null;
        String assetId = null;
        String cuid = bindCardRequest.getUserId();
        // 借款二次绑卡
        if (SmsScene.LEND.equals(scene)) {
            LendOrder lendOrder = lendOrderWrapMapper.queryBySerialAndChannel(bindCardRequest.getRequestNo(), channel);
            bankCardNo = lendOrder.getBankCardNo();
            // 获取用户最新试算记录获取资方
            LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(cuid, HttpReqContextLocal.getChannel());
            PreconditionUtil.checkArgument(lendTrailLog != null && lendTrailLog.getCuid().equals(cuid), () -> new ParamCheckException("平台用户号非法"));
            assetBank = lendTrailLog.getBank();
            assetId = lendTrailLog.getAssetId();
            this.checkCardSign(cuid, bankCardNo, assetBank);
        }
        // 还款二次绑卡
        if (SmsScene.REPAY.equals(scene)) {
            final BindCard bindCard = bindCardWrapMapper.querySignPaymentByCuidAndChannel(cuid, channel);
            PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(bindCard), () -> new ParamCheckException("平台用户号非法"));
            bankCardNo = bindCard.getBankCardNo();
            // 获取用户最新试算记录获取资方
            RepayTrailLog repayTrailLog = repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(cuid, HttpReqContextLocal.getChannel());
            PreconditionUtil.checkArgument(repayTrailLog != null && repayTrailLog.getCuid().equals(cuid), () -> new ParamCheckException("未找到还款试算记录"));
            assetBank = repayTrailLog.getBank();
            assetId = repayTrailLog.getAssetId();
            this.checkCardSign(cuid, bankCardNo, assetBank);
        }

        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(bankCardNo), () -> new ParamCheckException("银行卡号为空"));
        final BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(cuid, channel, bankCardNo);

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

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }

    private boolean checkCardSign(String cuid, String bankCard, String assetBank) {
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(cuid, HttpReqContextLocal.getChannel(), bankCard, assetBank);
        //验证码发送间隔校验
        if (bindCard != null && !StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus())
                && (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamCheckException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        return null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
    }
}
