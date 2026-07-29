package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmBankCode;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmSmsType;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.feignclient.CardBinFeignClient;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * <pre>
 * 小赢卡贷绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class DxmTradeSmsConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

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
    private CardBinFeignClient cardBinFeignClient;
    @Resource
    private IVcodeService vcodeService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private ICreditQueryService creditQueryService;

    @Override
    public String scene() {
        return RouteKey.TRADE_SMS;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        BindCardRequest bindCardRequest = (BindCardRequest) requestBody;
        final String openId = bindCardRequest.getUserId();
        final String channel = ParameterThreadLocal.getRequestChannel();

        // 短信发送场景
        Integer smsType = (Integer) JSONPath.read(req.toString(), "$.data.bizMsg.smsType");
        PreconditionUtil.checkArgument(ObjectUtil.isNotNull(smsType), () -> new ParamCheckException("smsType不能为空"));
        DxmSmsType scene = DxmSmsType.valueFrom(smsType);
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(scene), () ->
                new ServiceException(ChannelBusinessErrorEnum.VCODE_TEMPLATE_ERROR, "smsType非法"));

        // 二次绑卡
        String assetBank = null;
        String assetId = null;
        // 借款二次绑卡
        if (DxmSmsType.LEND.equals(scene)) {
            // 获取用户最新LEND试算记录获取资方
            LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(openId, HttpReqContextLocal.getChannel());
            PreconditionUtil.checkArgument(lendTrailLog != null && lendTrailLog.getCuid().equals(openId), () -> new ParamCheckException("未调用用信试算"));
            assetBank = lendTrailLog.getBank();
            assetId = lendTrailLog.getAssetId();
            this.checkCardSign(openId, bindCardRequest.getBankCard(), assetBank);
            bindCardRequest.setCheckVcodeInterval(false);
        }
        // 还款二次绑卡
        if (DxmSmsType.REPAY.equals(scene)) {
            // 获取用户最新试算记录获取资方
            RepayTrailLog repayTrailLog = repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(openId, HttpReqContextLocal.getChannel());
            PreconditionUtil.checkArgument(repayTrailLog != null && repayTrailLog.getCuid().equals(openId), () -> new ParamCheckException("未调用还款试算"));
            assetBank = repayTrailLog.getBank();
            assetId = repayTrailLog.getAssetId();
            this.checkCardSign(openId, bindCardRequest.getBankCard(), assetBank);
            bindCardRequest.setCheckVcodeInterval(false);
        }

        if (DxmSmsType.BIND_CARD.equals(scene)) {
            // 验证码发送间隔校验
            final String mobile = bindCardRequest.getMobile();
            Vcode vcode = vcodeService.getLastSeqNo(mobile, VcodeTemplateEnum.BIND_DEBIT.name());
            if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < VCODE_INTERVAL) {
                throw new ServiceException(ChannelBusinessErrorEnum.SMS_INTERVAL_ERROR, "短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
            }
            bindCardRequest.setCheckVcodeInterval(false);
        }
        CardBinResp cardBin = cardBinFeignClient.getCardBin(bindCardRequest.getBankCard(), CardType.DEBIT.name(), false);
        if (Objects.nonNull(cardBin)) {
            final String bankCode = DxmBankCode.codeFromInnerCode(cardBin.getBankAbbr());
            if (StringUtils.isBlank(bankCode)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_BANK);
            }
            bindCardRequest.setBankNo(cardBin.getBankAbbr());
            bindCardRequest.setBankName(cardBin.getBankShortName());
        }
        bindCardRequest.setAssetBank(assetBank);
        bindCardRequest.setAssetId(assetId);

        // 预借款绑卡
        final boolean supportPreLendModel = configsUtil.commonInGray(CommonGraySwitch.SUPPORT_PRE_LEND_MODEL, channel, bindCardRequest.getUserId());
        if (supportPreLendModel) {
            final boolean credit = creditQueryService.isCredit(bindCardRequest.getUserId(), channel);
            if (!credit) {
                bindCardRequest.setBindCardWithoutUid(Indicator.Y);
                bindCardRequest.setBusinessType(ApiBusinessTypeEnum.API_ASSET.name());
            }
        }
        return bindCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            DxmResCode resCode = DxmResCode.F10005;
            if (ChannelBusinessErrorEnum.SMS_INTERVAL_ERROR.getCode().equals(responseBody.getReasonCode())) {
                resCode = DxmResCode.F10004;
            }
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(responseBody.getReasonCode())) {
                resCode = DxmResCode.F40001;
            }
            if (ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode().equals(responseBody.getReasonCode()) ||
                    ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode().equals(responseBody.getReasonCode()) ||
                    ChannelBusinessErrorEnum.SINGING_ERROR.getCode().equals(responseBody.getReasonCode())) {
                resCode = DxmResCode.F10006;
            }
            if (ChannelBusinessErrorEnum.NOT_SUPPORT_BANK.getCode().equals(responseBody.getReasonCode())) {
                resCode = DxmResCode.F40002;
            }
            return super.error(resCode, responseBody.getReasonMsg());
        }
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.SMS_INTERVAL_ERROR.getCode().equals(errorCode)) {
                resCode = DxmResCode.F10004;
            }
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(errorCode)) {
                resCode = DxmResCode.F40001;
            }
            if (ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode().equals(errorCode) ||
                    ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode().equals(errorCode) ||
                    ChannelBusinessErrorEnum.SINGING_ERROR.getCode().equals(errorCode)) {
                resCode = DxmResCode.F10006;
            }
            if (ChannelBusinessErrorEnum.NOT_SUPPORT_BANK.getCode().equals(errorCode)) {
                resCode = DxmResCode.F40002;
            }
        }
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode, errorMessage);
    }

    private boolean checkCardSign(String openId, String bankCard, String assetBank) {
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(openId, HttpReqContextLocal.getChannel(), bankCard, assetBank);
        //验证码发送间隔校验
        if (bindCard != null && !StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus()) && (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ServiceException(ChannelBusinessErrorEnum.SMS_INTERVAL_ERROR, "短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - bindCard.getUpdatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        return null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
    }


    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }


}
