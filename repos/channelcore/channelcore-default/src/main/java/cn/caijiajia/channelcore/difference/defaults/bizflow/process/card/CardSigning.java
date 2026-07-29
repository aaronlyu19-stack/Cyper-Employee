package cn.caijiajia.channelcore.difference.defaults.bizflow.process.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.constants.enums.TrackingStatus;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.CardConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.TrackingBo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.BizFlowKey;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * <pre>
 * 签约验证
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Slf4j
@Service("cardSigning")
public class CardSigning extends BaseChannelProcess {

    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        final CardSigningInBo cardSigningInBo = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.CARD_SIGNING_IN_BO.getCode(), new TypeToken<CardSigningInBo>() {
        });
        PreconditionUtil.checkArgument(cardSigningInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        final String channel = cardSigningInBo.getChannel();

        UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(cardSigningInBo.getUserId(), channel);
        //执行绑卡验码并埋点
        boolean cardSigning = lendTrackingService.tracking(cardSigningInBo, this::cardSigningV2,
                LendBizActionCode.TRADE_APILEND_CARD_SIGN,
                userInfo.getUid(),userInfo.getChannel(),
                this::judgeResult,cardSigningInBo.getLoanLifeToken());

        processContext.addFact(BizFact.BIND_CARD_SIGN_RESULT.getCode(), cardSigning ? Indicator.Y.name() : Indicator.N.name());

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        final CardConfig cardConfig = channelConfig.getCardConfig();
        // 借款提交回调
        final String thirdOrderNo = cardSigningInBo.getThirdOrderNo();
        if (cardConfig.isSignAndLendSubmit() && StringUtils.isNotBlank(thirdOrderNo)) {
            this.lendSubmit(channel, thirdOrderNo);
        }
        // 还款提交回调
        final String repaySerial = cardSigningInBo.getRepaySerial();
        if (cardConfig.isSignAndRepaySubmit() && StringUtils.isNotBlank(repaySerial)) {
            this.repaySubmit(channel, repaySerial);
        }
        return createSuccessProcessResult();
    }

    private TrackingBo judgeResult(boolean result) {
        return BooleanUtils.isFalse(result)?new TrackingBo().setStatus(TrackingStatus.FAIL):null;
    }

    private Boolean cardSigningV2(CardSigningInBo cardSigningInBo){
        IBindCardService bindCardService = (IBindCardService) SpringContextHelper.getBean("bindCardServiceImpl", IBindCardService.class);
        return bindCardService.cardSigningV2(cardSigningInBo);
    }

    /**
     * 还款提交回调
     *
     * @param channel
     * @param repaySerial
     */
    private void repaySubmit(String channel, String repaySerial) {
        String key = "CC:BF:repaySubmit:" + repaySerial + channel;
        try {
            distributedLock.lock(key);
            log.info("######还款提交:" + key);
            RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(repaySerial, channel);
            PreconditionUtil.checkArgument(repayOrder != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            if (!RepayOrderStatusEnum.SUBMIT_FAIL.name().equals(repayOrder.getStatus())) {
                return;
            }
            final String extInfo = repayOrder.getExtInfo();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(extInfo), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            final JSONObject extInfoObj = JSONObject.parseObject(extInfo);
            final String repaySubmitRequest = extInfoObj.getString("repaySubmitRequest");
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(repaySubmitRequest), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            final RepaySubmitRequest request = JSONObject.parseObject(repaySubmitRequest, RepaySubmitRequest.class);
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.CHANNEL.getCode(), channel);
            bizFlowExeService.runBizFlow(BizFlowKey.REPAY_SUBMIT_PROCESS.getBizKey(),
                    UuidUtil.randomUUID(), BizContext.builder().repaySubmitRequest(request).build(), facts);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 借款提交回调
     *
     * @param channel
     * @param thirdOrderNo
     */
    private void lendSubmit(String channel, String thirdOrderNo) {
        String key = "CC:BF:lendSubmit:" + thirdOrderNo + channel;
        try {
            distributedLock.lock(key);
            log.info("######借款提交:" + key);
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(thirdOrderNo, channel);
            PreconditionUtil.checkArgument(lendOrder != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            if (!LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendOrder.getLoanStatus())) {
                return;
            }
            LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendOrder.getSerial(), channel);
            PreconditionUtil.checkArgument(lendOrderExt != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            final String extInfo = lendOrderExt.getExtInfo();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(extInfo), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            final JSONObject extInfoObj = JSONObject.parseObject(extInfo);
            final String lendSubmitRequest = extInfoObj.getString("lendSubmitRequest");
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(lendSubmitRequest), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            final LendSubmitRequest request = JSONObject.parseObject(lendSubmitRequest, LendSubmitRequest.class);
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.CHANNEL.getCode(), channel);
            bizFlowExeService.runBizFlow(BizFlowKey.LEND_SUBMIT_PROCESS.getBizKey(),
                    UuidUtil.randomUUID(), BizContext.builder().lendSubmitRequest(request).build(), facts);
        }finally {
            distributedLock.unlock(key);
        }

    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        if (e instanceof ServiceException) {
            ServiceException ex = (ServiceException) e;
            final String errorCode = ex.getErrorCode();
            processContext.addFact(BizFact.BIND_CARD_SIGN_RESULT.getCode(), Indicator.N.name());
            processContext.addFact(BizFact.BIND_CARD_SIGN_ERROR.getCode(), errorCode);
            processContext.addFact(BizFact.ERROR_MSG.getCode(), ex.getErrorMessage());
            if (ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode().equals(errorCode)
                    || ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(errorCode)
                    || ChannelBusinessErrorEnum.SINGING_ERROR.getCode().equals(errorCode)
                    || ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode().equals(errorCode)) {
                log.info("card singing error...");
                return createSuccessProcessResult();
            }
        }
        processContext.addFact(BizFact.BIND_CARD_SIGN_ERROR.getCode(), ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "签约验证";
    }
}
