package cn.caijiajia.channelcore.difference.skzx.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.card.BankCode;
import cn.caijiajia.channelcore.difference.skzx.constants.card.BindCardReasonCode;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.card.SkzxBindCardRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.card.SkzxBindCardResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;


/**
 * <pre>
 * 绑卡请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "bindCard")
public class SkzxBindCardConvertor extends SkzxGroovyHttpConvertor {

    private static final String SKZX_BIND_CARD_REQUEST = "skzxBindCardRequest";

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private IUserService userService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        SkzxBindCardRequest skzxBindCardRequest = JSON.parseObject(requestBody, SkzxBindCardRequest.class);
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SKZX_BIND_CARD_REQUEST, skzxBindCardRequest);
        ValidateUtil.validate(skzxBindCardRequest);
        final String openId = skzxBindCardRequest.getUserId();
        final String bankCard = skzxBindCardRequest.getBankCardNo();

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.SKZX_ROUTENAME);
//        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        if(Objects.isNull(userApply)){
            userService.registerUser(SystemConstant.SKZX_ROUTENAME,openId,skzxBindCardRequest.getUserMobile(), DigestUtils.md5Hex(skzxBindCardRequest.getUserMobile()));
        }else{
            ////埋点 traceUser
            HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        }

        // 检查是否已签约PAYMENT
        boolean signPayment = this.checkCardSign(openId, bankCard, CommonConsts.PAYMENT_BIND_CARD);
        // 二次绑卡
        String assetBank = null;
        String assetId = null;
        boolean signAsset = false;
        String certificationCode = skzxBindCardRequest.getCertificationCode();
        if (StringUtils.isNotBlank(certificationCode) && signPayment) {
            // 借款二次绑卡
            if (certificationCode.startsWith(SkzxConstants.LEND_CERTIFICATION_CODE_PREFIX)) {
                certificationCode = StringUtils.removeStart(certificationCode, SkzxConstants.LEND_CERTIFICATION_CODE_PREFIX);
                LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogBySerialAndChannelLatest(certificationCode, HttpReqContextLocal.getChannel());
                PreconditionUtil.checkArgument(lendTrailLog != null && lendTrailLog.getCuid().equals(openId), () -> new ParamConvertException("certificationCode Illegal"));
                assetBank = lendTrailLog.getBank();
                assetId = lendTrailLog.getAssetId();
                signAsset = this.checkCardSign(openId, bankCard, assetBank);
            }
            // 还款二次绑卡
            if (certificationCode.startsWith(SkzxConstants.REPAY_CERTIFICATION_CODE_PREFIX)) {
                certificationCode = StringUtils.removeStart(certificationCode, SkzxConstants.REPAY_CERTIFICATION_CODE_PREFIX);
                RepayTrailLog repayTrailLog = repayTrailLogWrapMapper.getRepayTrailLogBySerialAndChannelLatest(certificationCode, HttpReqContextLocal.getChannel());
                PreconditionUtil.checkArgument(repayTrailLog != null && repayTrailLog.getCuid().equals(openId), () -> new ParamConvertException("certificationCode Illegal"));
                assetBank = repayTrailLog.getBank();
                assetId = repayTrailLog.getAssetId();
                signAsset = this.checkCardSign(openId, bankCard, assetBank);
            }
        }
        // 检查是否已签约
        if (signPayment && signAsset) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(), ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getMsg());
        }

        return BindCardRequest.builder()
                .bankCard(bankCard)
                .bankNo(BankCode.valueFrom(skzxBindCardRequest.getBankCode()))
                .cardType(CardType.DEBIT.name())
                .idNumber(skzxBindCardRequest.getIdCardNo())
                .requestNo(skzxBindCardRequest.getCertificationApplyNo())
                .userId(openId)
                .userMobile(skzxBindCardRequest.getUserMobile())
                .userName(skzxBindCardRequest.getUserName())
                .assetBank(assetBank)
                .assetId(assetId)
                .businessType(Objects.isNull(userApply)?ApiBusinessTypeEnum.API_ASSET.name():null)
                .build();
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

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof BindCardResponse, () -> new ParamConvertException("BindCardResponse Illegal"));
        BindCardResponse defaultResponseBody = (BindCardResponse) obj;
        if (RespChannelCoreCode.isSuccess(defaultResponseBody.getResult())) {
            return this.buildBindCardResponse()
                    .result(CommonResult.S.name())
                    .cdKey(defaultResponseBody.getSeqNo())
                    .build();
        }
        String reasonCode = defaultResponseBody.getReasonCode();
        // 系统异常
        if (ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode().equals(reasonCode)) {
            return this.buildBindCardResponse()
                    .result(CommonResult.F.name())
                    .reasonCode(BindCardReasonCode.ICE3719.name())
                    .reasonMsg(BindCardReasonCode.ICE3719.getMsg())
                    .build();
        }
        // 卡已鉴权
        if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(reasonCode)) {
            return this.buildBindCardResponse()
                    .result(CommonResult.F.name())
                    .reasonCode(BindCardReasonCode.ICE3718.name())
                    .reasonMsg(BindCardReasonCode.ICE3718.getMsg())
                    .build();
        }
        return this.buildBindCardResponse()
                .result(CommonResult.F.name())
                .reasonCode(BindCardReasonCode.ICE3717.name())
                .reasonMsg(StringUtils.defaultIfBlank(defaultResponseBody.getReasonMsg(), BindCardReasonCode.ICE3717.getMsg()))
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            final String errorMessage = ex.getErrorMessage();
            return this.buildBindCardResponse()
                    .result(CommonResult.F.name())
                    .reasonCode(BindCardReasonCode.ICE3717.name())
                    .reasonMsg(StringUtils.defaultIfBlank(errorMessage, BindCardReasonCode.ICE3717.getMsg()))
                    .build();
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorCode = ex.getErrorCode();
            final String errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(errorCode)) {
                return this.buildBindCardResponse()
                        .result(CommonResult.F.name())
                        .reasonCode(BindCardReasonCode.ICE3718.name())
                        .reasonMsg(BindCardReasonCode.ICE3718.getMsg())
                        .build();
            }
            return this.buildBindCardResponse()
                    .result(CommonResult.F.name())
                    .reasonCode(BindCardReasonCode.ICE3717.name())
                    .reasonMsg(StringUtils.defaultIfBlank(errorMessage, BindCardReasonCode.ICE3717.getMsg()))
                    .build();
        }
        return super.exceptionConvert(throwable);
    }

    /**
     * 构建响应对象
     *
     * @return
     */
    private SkzxBindCardResponse.SkzxBindCardResponseBuilder buildBindCardResponse() {
        SkzxBindCardRequest bindCardRequest = (SkzxBindCardRequest) HttpReqContextLocal.getArgs().get(SKZX_BIND_CARD_REQUEST);
        return SkzxBindCardResponse.builder()
                .userId(Optional.ofNullable(bindCardRequest).map(SkzxBindCardRequest::getUserId).orElse(null))
                .certificationApplyNo(Optional.ofNullable(bindCardRequest).map(SkzxBindCardRequest::getCertificationApplyNo).orElse(null));
    }
}
