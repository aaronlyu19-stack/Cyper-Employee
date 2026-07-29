package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardReq;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.SecondBindCardMode;
import cn.caijiajia.channelcoreapi.constants.card.TransStatus;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.*;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.payment.PaymentContractBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.payment.IPaymentDelegator;
import cn.caijiajia.channelcoreapi.integration.paymentengine.IPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendTrialRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialRecordService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 校验是否绑卡处理类
 *
 * @author 黄士民
 * @date 2025/2/24 14:27
 */
@Slf4j
@Service("apiCheckBindCardService")
public class CheckBindCardService {

    @Autowired
    private UserService userService;
    @Autowired
    private UserLabelService userLabelService;
    @Autowired
    private LendTrialRecordService lendTrialRecordService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private QueryCardService queryCardService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private RepayPlanQueryService repayPlanQueryService;

    /**
     * 判断借还款是否需要二次绑卡
     *
     * @param reBindCardCheckBO 二次绑卡检查BO
     * @return true-需要，false-不需要
     */
    public boolean needReBindCard(ReBindCardCheckBO reBindCardCheckBO) {
        String uid = reBindCardCheckBO.getUid();
        String bank = reBindCardCheckBO.getBank();
        String assetId = reBindCardCheckBO.getAssetId();
        String channel = reBindCardCheckBO.getChannel();
        String bankCardNo = reBindCardCheckBO.getBankCardNo();
        final BindCardScene bindScene = reBindCardCheckBO.getBindScene();
        try {
            // 绑定过指定次数
            final Boolean needReBindCardByBindCardTimes = this.needReBindCardByBindCardTimes(channel, bankCardNo, uid, bindScene);
            if (needReBindCardByBindCardTimes != null && needReBindCardByBindCardTimes) {
                log.info("用户ID:{} 渠道:{} 银行卡:{} 已绑定过指定次数", uid, channel, bankCardNo);
                return true;
            }
            // 绑定过指定支付通道即可场景
            final Boolean needReBindCardByPayChannel = this.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);
            if (needReBindCardByPayChannel != null) {
                log.info("用户ID:{} 渠道:{} 银行卡:{} 已绑定过指定支付通道", uid, channel, bankCardNo);
                return needReBindCardByPayChannel;
            }

            IPaymentEngineDelegator paymentEngineDelegator = delegatorFactory.getPaymentEngineDelegator();
            // 简易模式查询PE已绑支付通道，存在则返回true
            if (SecondBindCardMode.SIMPLE.equals(reBindCardCheckBO.getSecondBindCardMode())) {
                CardContractChannelBO cardContractChannelBO = paymentEngineDelegator.queryContractChannel(uid, bankCardNo, bank, assetId);
                List<CardChannelBO> contractChannelVoList = Optional.ofNullable(cardContractChannelBO)
                        .map(CardContractChannelBO::getContractChannelVoList)
                        .orElse(Lists.newArrayList());
                List<String> fundSignChannelList = Optional.ofNullable(cardContractChannelBO)
                        .map(CardContractChannelBO::getFundSignChannelList).orElse(Lists.newArrayList());
                final boolean cardSignAnyContract = contractChannelVoList.stream()
                        .noneMatch(vo -> fundSignChannelList.contains(vo.getThirdPartyContractChannel())
                                || fundSignChannelList.contains(vo.getThirdPartyChannel()));
                log.info("checkCardSignAnyContract->用户ID:{} 银行卡:{} 资金包:{} 是否已签约任一支付通道:{}", uid, bankCardNo, assetId, cardSignAnyContract);
                return cardSignAnyContract;
            }

            //完整模式，查询PE绑卡记录
            QueryBindCardTransBO bindCardTransBO = new QueryBindCardTransBO()
                    .setUid(uid)
                    .setBankCardNo(bankCardNo)
                    .setAssetBank(bank)
                    .setAssetId(assetId)
                    .setChannel(channel)
                    .setTransStatus(TransStatus.SUCCESS);
            List<BindCardTransBO> cardTransBOList = paymentEngineDelegator.queryBindCardTrans(bindCardTransBO);
            return CollectionUtils.isEmpty(cardTransBOList);
        } catch (Exception e) {
            // 发生异常时不处理,仍然走原二次绑卡流程,不影响主流程
            log.error("needReBindCard check error, reBindCardCheckBO:{}", JSON.toJSONString(reBindCardCheckBO), e);
            return true;
        }
    }

    /**
     * 校验客户中心是否存在绑卡记录
     *
     * @param channel    渠道
     * @param uid        还呗uid
     * @param bankCardNo 银行卡
     */
    public void checkCustomerCardIsExist(String channel, String uid, String bankCardNo) {
        List<CardBO> cardList = queryCardService.findCardList(channel, uid);
        ValidateUtil.checkArgument(cardList.stream().anyMatch(it -> it.getCardNo().equals(bankCardNo)), ResponseEnum.BIND_CARD_RECORD_NOT_EXIST);
    }

    /**
     * 校验是否需要绑卡
     *
     * @param checkBindCardBO 校验绑卡对象
     * @return Indicator
     */
    public Indicator checkBindCard(CheckBindCardBO checkBindCardBO) {
        if (StringUtils.isNotBlank(checkBindCardBO.getLendSerial())) {
            LendRecord lendRecord = lendRecordService.getLendRecord(checkBindCardBO.getLendSerial());
            Optional.ofNullable(lendRecord).map(LendRecord::getChannelLendSerial).ifPresent(checkBindCardBO::setChannelLendSerial);
        }
        // 不传场景默认绑卡,一定需要去绑卡
        final BindCardScene bindScene = checkBindCardBO.getBindScene();
        final String channel = checkBindCardBO.getChannel();
        final String cuid = checkBindCardBO.getCuid();
        final String channelCreditSerial = checkBindCardBO.getChannelCreditSerial();
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(cuid, channelCreditSerial), "用户id和授信流水号不能同时为空");
        // 获取用户id
        final UserMapping userMapping = userService.getUserMappingOrThrow(channel, cuid, channelCreditSerial);
        final String uid = userMapping.getUid();
        checkBindCardBO.setUid(uid);
        if (StringUtils.isBlank(checkBindCardBO.getCuid())) {
            checkBindCardBO.setCuid(userMapping.getCuid());
        }
        // 获取业务类型
        ApiBusinessTypeEnum businessType = userLabelService.getUserLabel(uid, channel);
        if (ApiBusinessTypeEnum.API_LIGHT.equals(businessType)) {
            // 轻资产一定要绑卡
            return Indicator.Y;
        }
        final String bankCardNo = checkBindCardBO.getBankCardNo();
        // 绑定过指定次数
        final Boolean needReBindCardByBindCardTimes = this.needReBindCardByBindCardTimes(channel, bankCardNo, uid, bindScene);
        if (needReBindCardByBindCardTimes != null && needReBindCardByBindCardTimes) {
            return Indicator.Y;
        }
        // 绑定过指定支付通道即可场景
        final Boolean needReBindCardByPayChannel = this.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);
        if (needReBindCardByPayChannel != null) {
            return needReBindCardByPayChannel ? Indicator.Y : Indicator.N;
        }
        // 匹配资方
        String bank = null;
        String assetId = null;
        final Pair<String, String> bindCardAssetBankPair = this.matchBindCardAssetBank(businessType, bindScene, channel, uid,
                checkBindCardBO.getChannelLendTrialSerial(), checkBindCardBO.getChannelLendSerial());
        if (BindCardScene.isLendOrRepay(bindScene)) {
            if (bindCardAssetBankPair == null) {
                throw new ApiBizException(ResponseEnum.BIND_CARD_SMS_SEND_ERROR, "绑卡场景匹配资方失败");
            }
            bank = bindCardAssetBankPair.getKey();
            assetId = bindCardAssetBankPair.getValue();
        }
        // 查询是否绑卡过
        final List<BindCardTransBO> bindCardTransBOList = this.queryBindCardSuccessTrans(channel, bankCardNo, uid, bank, assetId);
        return CollectionUtils.isEmpty(bindCardTransBOList) ? Indicator.Y : Indicator.N;
    }

    /**
     * 匹配绑卡的资方
     *
     * @param businessType           业务类型
     * @param bindScene              绑卡场景
     * @param channel                渠道
     * @param uid                    用户id
     * @param channelLendTrialSerial 渠道借款试算流水号- 借款场景传
     * @param channelLendSerial      渠道借款流水号- 还款场景传
     * @return Pair<String, String>
     */
    public Pair<String, String> matchBindCardAssetBank(ApiBusinessTypeEnum businessType, BindCardScene bindScene, String channel, String uid, String channelLendTrialSerial, String channelLendSerial) {
        if (ApiBusinessTypeEnum.API_LIGHT.equals(businessType)) {
            return matchLightBindCardAssetBank(channel, uid);
        }
        if (BindCardScene.LEND.equals(bindScene)) {
            LendTrialRecord lendTrialRecord;
            if (StringUtils.isNotBlank(channelLendTrialSerial)) {
                lendTrialRecord = lendTrialRecordService.findRecordByTrialSerial(channelLendTrialSerial, channel);
            } else {
                lendTrialRecord = lendTrialRecordService.findLastByChannelAndUid(channel, uid);
            }
            ValidateUtil.checkArgument(lendTrialRecord != null, ResponseEnum.BIND_CARD_SCENE_ERROR, "需要先进行借款试算");
            return Pair.of(lendTrialRecord.getBank(), lendTrialRecord.getAssetId());
        }
        if (BindCardScene.REPAY.equals(bindScene)) {
            if (StringUtils.isNotBlank(channelLendSerial)) {
                final LendRecord lendRecord = lendRecordService.queryByChannelSerialAndChannel(channel, channelLendSerial);
                ValidateUtil.checkArgument(lendRecord != null, ResponseEnum.BIND_CARD_SCENE_ERROR, "需要先进行借款");
                StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(lendRecord.getUid(), lendRecord.getOrderNo(), null);
                ValidateUtil.checkArgument(stageOrderBO != null, ResponseEnum.BIND_CARD_SCENE_ERROR, "未查询到借款订单");
                return Pair.of(stageOrderBO.getAssetBank(), stageOrderBO.getAssetId());
            }
        }
        return null;
    }

    /**
     * 是否需要重新绑卡-指定支付通道场景
     * 非此场景返回null
     * 此场景返回true / false
     *
     * @param channel    渠道
     * @param bankCardNo 卡号
     * @param uid        用户id
     * @param bindScene  绑卡场景
     * @return 是否需要重新绑卡
     */
    public Boolean needReBindCardByPayChannel(String channel, String bankCardNo, String uid, BindCardScene bindScene) {
        // 场景为空时不处理
        if (bindScene == null) {
            return null;
        }

        Indicator loanBindAssignedPayChannel;
        List<String> loanAssignedPayChannelList;

        // 获取配置
        if (BindCardScene.LEND.equals(bindScene)) {
            LendConfig lendConfig = channelConfigService.getLendConfig(channel);
            if (lendConfig == null) {
                return null;
            }
            loanBindAssignedPayChannel = lendConfig.getLoanBindAssignedPayChannel();
            loanAssignedPayChannelList = lendConfig.getLoanAssignedPayChannelList();
        } else if (BindCardScene.REPAY.equals(bindScene)) {
            RepayConfig repayConfig = channelConfigService.getRepayConfig(channel);
            if (repayConfig == null) {
                return null;
            }
            loanBindAssignedPayChannel = repayConfig.getRepayBindAssignedPayChannel();
            loanAssignedPayChannelList = repayConfig.getRepayAssignedPayChannelList();
        } else {
            // 不支持的场景
            return null;
        }

        // 判断是否启用指定支付通道绑卡
        if (!Indicator.isTrue(loanBindAssignedPayChannel) || CollectionUtils.isEmpty(loanAssignedPayChannelList)) {
            return null;
        }

        // 未绑定channel,需要重新绑定
        int bindCardTimes = this.bindCardTimes(channel, bankCardNo, uid);
        if (bindCardTimes <= 0) {
            return true;
        }

        IPaymentDelegator paymentDelegator = delegatorFactory.getPaymentDelegator();
        List<PaymentContractBO> paymentContractList = paymentDelegator.querySignContractInfo(uid, bankCardNo);
        // 未签约支付通道,需要重新绑定
        if (CollectionUtils.isEmpty(paymentContractList)) {
            return true;
        }

        // 已签约指定支付通道,不需要重新绑卡,否则需要重新绑卡
        boolean anyMatch = paymentContractList.stream()
                .anyMatch(it -> loanAssignedPayChannelList.contains(it.getThirdPartyChannel()));

        return !anyMatch;
    }


    /**
     *  根据配置检查绑卡次数
     *
     * @param channel    渠道
     * @param bankCardNo 卡号
     * @param uid        用户id
     * @param bindScene  绑卡场景
     * @return 绑卡次数是否足够
     */
    public Boolean needReBindCardByBindCardTimes(String channel, String bankCardNo, String uid, BindCardScene bindScene) {
        Integer requiredBindCardTimes = getRequiredBindCardTimes(channel, bindScene);
        return requiredBindCardTimes > bindCardTimes(channel, bankCardNo, uid);
    }

    /**
     * 获取绑卡次数要求
     * @param channel 渠道
     * @param bindScene 绑卡场景
     * @return 次数
     */
    private Integer getRequiredBindCardTimes(String channel, BindCardScene bindScene) {
        int requiredBindCardTimes = 1;
        if (bindScene == BindCardScene.LEND) {
            LendConfig lendConfig = channelConfigService.getLendConfig(channel);
            requiredBindCardTimes = Optional.ofNullable(lendConfig).map(LendConfig::getLoanBindCardTimes).orElse(1);

        } else if (bindScene == BindCardScene.REPAY) {
            RepayConfig repayConfig = channelConfigService.getRepayConfig(channel);
            requiredBindCardTimes = Optional.ofNullable(repayConfig).map(RepayConfig::getRepayBindCardTimes).orElse(1);
        }
        return requiredBindCardTimes;
    }

    /**
     * 获取绑卡次数
     * @param channel 渠道
     * @param bankCardNo 卡号
     * @param uid uid
     * @return 绑卡次数
     */
    private int bindCardTimes(String channel, String bankCardNo, String uid) {
        QueryBindCardTransBO bindCardTransBO = new QueryBindCardTransBO()
                .setUid(uid)
                .setBankCardNo(bankCardNo)
                .setChannel(channel)
                .setTransStatus(TransStatus.SUCCESS);
        final IPaymentEngineDelegator paymentEngineDelegator = delegatorFactory.getDelegator(IPaymentEngineDelegator.class);
        List<BindCardTransBO> cardTransBOList = paymentEngineDelegator.queryBindCardTrans(bindCardTransBO);
        return cardTransBOList != null ? cardTransBOList.size() : 0;
    }

    /**
     * 轻资产匹配绑卡的资方
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return Pair<String, String>
     */
    private Pair<String, String> matchLightBindCardAssetBank(String channel, String uid) {
        return null;
    }

    /**
     * 查询绑卡成功记录
     *
     * @param channel 渠道
     * @param cardNo  卡号
     * @param uid     用户id
     * @param bank    银行
     * @param assetId 资方
     * @return List<BindCardTransBO>
     */
    public List<BindCardTransBO> queryBindCardSuccessTrans(String channel, String cardNo, String uid, String bank, String assetId) {
        final IPaymentEngineDelegator paymentEngineDelegator = delegatorFactory.getDelegator(IPaymentEngineDelegator.class);
        QueryBindCardTransBO queryBindCardTransBO = new QueryBindCardTransBO()
                .setUid(uid)
                .setChannel(channel)
                .setBankCardNo(cardNo)
                .setAssetBank(bank)
                .setAssetId(assetId)
                .setTransStatus(TransStatus.SUCCESS);
        return paymentEngineDelegator.queryBindCardTrans(queryBindCardTransBO);
    }

    /**
     * 完善绑卡请求
     * @param checkBindCardBO 绑卡请求
     * @return 绑卡请求
     */
    public BindCardReq enhanceBindCardReq(CheckBindCardBO checkBindCardBO) {
        if (StringUtils.isAnyBlank(checkBindCardBO.getIdentificationNo(), checkBindCardBO.getUserName(), checkBindCardBO.getMobile())) {
            BindCardRecord bindCardRecord = queryCardService.queryLastBindCardRecord(checkBindCardBO.getChannel(), checkBindCardBO.getCuid(), checkBindCardBO.getBankCardNo(),null);
            ValidateUtil.checkArgument(bindCardRecord != null, ResponseEnum.BIND_CARD_RECORD_NOT_EXIST);
            checkBindCardBO.setIdentificationNo(bindCardRecord.getIdNo());
            checkBindCardBO.setUserName(bindCardRecord.getName());
            checkBindCardBO.setMobile(bindCardRecord.getMobile());
        }
        return BindCardMapping.INSTANCE.convertBindCardReq(checkBindCardBO);
    }
}
