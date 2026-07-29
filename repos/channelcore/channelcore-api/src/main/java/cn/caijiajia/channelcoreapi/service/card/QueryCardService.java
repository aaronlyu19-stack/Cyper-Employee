package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.card.QueryBindCardReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardInfoBO;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.card.SupportBankBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigFundPartnerBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.fundconfig.IFundConfigDelegator;
import cn.caijiajia.channelcoreapi.repository.BindCardRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendTrialRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialRecordService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.google.common.collect.Lists;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 卡查询相关服务类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/17
 */
@Slf4j
@Service("apiQueryCardService")
@Setter
public class QueryCardService {

    @Autowired
    protected ChannelConfigService channelConfigService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private BindCardRecordRepository bindCardRecordRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private LendTrialRecordService lendTrialRecordService;

    @Autowired
    private CheckBindCardService checkBindCardService;

    /**
     * 查询支持的卡列表
     *
     * @param channel             渠道
     * @param cuid                渠道uid
     * @param channelCreditSerial 渠道进件流水号
     * @return 支持卡列表
     */
    public List<SupportBankBO> querySupportBankList(String channel, String cuid, String channelCreditSerial) {
        // 获取资方
        String assetBank = null;
        String assetId = null;
        if (!StringUtils.isAllBlank(cuid, channelCreditSerial)) {
            // 查询最近一次试算记录，填充资金包和资方
            final Optional<String> optionalUid = userService.getUid(channel, cuid, channelCreditSerial);
            if (optionalUid.isPresent()) {
                String uid = optionalUid.get();
                LendTrialRecord lastByChannelAndUid = lendTrialRecordService.findLastByChannelAndUid(channel, uid);
                if (lastByChannelAndUid != null) {
                    assetBank = lastByChannelAndUid.getBank();
                    assetId = lastByChannelAndUid.getAssetId();
                }
            }
        }
        log.info("查询支持的银行列表，渠道：{}，cuid：{}，channelCreditSerial：{}，assetBank：{}，assetId：{}", channel, cuid, channelCreditSerial, assetBank, assetId);
        // 查询支持的银行列表
        List<SupportBankBO> supportCardBOList = delegatorFactory.getPaymentEngineDelegator().getBankList(assetBank, assetId);
        if (CollectionUtil.isEmpty(supportCardBOList)) {
            return Lists.newArrayList();
        }
        // 转换银行code
        Map<String, String> channelBankNoMapping = channelConfigService.getChannelBankCodeMap(channel);
        if (MapUtil.isEmpty(channelBankNoMapping)) {
            return supportCardBOList;
        }
        supportCardBOList.forEach(supportBankBO -> {
            final String bankNo = supportBankBO.getBankNo();
            if (StringUtils.isNotBlank(bankNo) && channelBankNoMapping.containsKey(bankNo)) {
                supportBankBO.setBankNo(channelBankNoMapping.get(bankNo));
            }
        });
        return supportCardBOList;
    }


    /**
     * 查询绑卡列表
     *
     * @param cardReq 请求对象
     * @return 返回对象
     */
    public List<BindCardInfoBO> findBindCardRecordList(QueryBindCardReq cardReq) {
        String uid = userService.getUidOrThrow(cardReq.getChannel(), cardReq.getCuid(), cardReq.getChannelCreditSerial());
        List<CardBO> cardList = this.findCardList(cardReq.getChannel(), uid);
        // 读取配置对卡进行过滤
        if (Indicator.isTrue(cardReq.getFilterCardResult())) {
            cardReq.setUid(uid);
            cardList = filterCardList(cardList, cardReq);
        }
        return cardList.stream().map(BindCardMapping.INSTANCE::convertQueryBindCard).collect(Collectors.toList());
    }

    private List<CardBO> filterCardList(List<CardBO> cardList, QueryBindCardReq cardReq) {
        if (CollectionUtil.isEmpty(cardList)) {
            return Lists.newArrayList();
        }
        // 过滤绑卡次数
        List<CardBO> cardsFilterByBindCardTimes = filterByBindCardTimes(cardList, cardReq);
        // 过滤绑卡渠道
        return filterByPayChannel(cardsFilterByBindCardTimes, cardReq);

    }

    private List<CardBO> filterByPayChannel(List<CardBO> cardList, QueryBindCardReq cardReq) {
        if (CollectionUtil.isEmpty(cardList)) {
            return cardList;
        }
        return cardList.stream()
                .filter(cardBO -> !checkBindCardService.needReBindCardByPayChannel(cardReq.getChannel(), cardBO.getCardNo(), cardReq.getUid(), cardReq.getBindScene()))
                .collect(Collectors.toList());
    }

    private List<CardBO> filterByBindCardTimes(List<CardBO> cardList, QueryBindCardReq cardReq) {
        if (CollectionUtil.isEmpty(cardList)) {
            return cardList;
        }
        return cardList.stream()
                .filter(cardBO -> !checkBindCardService.needReBindCardByBindCardTimes(cardReq.getChannel(), cardBO.getCardNo(), cardReq.getUid(), cardReq.getBindScene()))
                .collect(Collectors.toList());
    }

    /**
     * 查询绑卡列表
     *
     * @param channel 渠道
     * @param uid     内部用户id
     * @return List<CardBO>
     */
    public List<CardBO> findCardList(String channel, String uid) {
        // 查询绑卡列表
        final ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getCustomerCenterDelegator();
        List<CardBO> cardInfoList = customerCenterDelegator.getCardInfoList(channel, uid);
        // 获取渠道银行编码映射
        Map<String, String> channelBankNoMapping = channelConfigService.getChannelBankCodeMap(channel);
        final UserMapping userMapping = userService.getUserMappingOrThrow(channel, uid);
        cardInfoList.forEach(card -> {
            String bankCode = card.getBankCode();
            // 转换渠道自定义渠道银行编码
            if (MapUtils.isNotEmpty(channelBankNoMapping) && channelBankNoMapping.containsKey(bankCode)) {
                card.setBankCode(channelBankNoMapping.get(bankCode));
            }
            // 转换默认卡
            if (StringUtils.equals(card.getCardId(), userMapping.getLastLendCard())) {
                card.setDefaultLendCard(Indicator.Y);
            }
            if (StringUtils.equals(card.getCardId(), userMapping.getLastRepayCard())) {
                card.setDefaultRepayCard(Indicator.Y);
            }
        });
        return cardInfoList;
    }

    /**
     * 获取最近一次的绑卡记录
     *
     * @param channel       渠道
     * @param cuid          渠道uid
     * @param bindCardNo    绑卡银行卡
     * @param bindCardScene 绑卡场景
     * @return 绑卡记录
     */
    public BindCardRecord queryLastBindCardRecord(String channel, String cuid, String bindCardNo, BindCardScene bindCardScene) {
        return bindCardRecordRepository.findLastRecord(channel, cuid, bindCardNo, bindCardScene);
    }

    /**
     * 根据渠道、绑卡流水号查询绑卡记录
     *
     * @param channel        渠道
     * @param bindCardSerial 绑卡流水号
     * @return 绑卡记录
     */
    public BindCardRecord findByChannelAndBindCardSerial(String channel, String bindCardSerial) {
        return bindCardRecordRepository.findByChannelAndBindCardSerial(channel, bindCardSerial);
    }

    /**
     * 根据渠道、验证流水号查询绑卡记录
     *
     * @param channel     渠道
     * @param transSerial 验证流水号
     * @return 绑卡记录
     */
    public BindCardRecord findByChannelAndTransSerial(String channel, String transSerial) {
        return bindCardRecordRepository.findByChannelAndTransSerial(channel, transSerial);
    }

    /**
     * 获取绑卡记录
     *
     * @param channel        渠道
     * @param cuid           渠道uid
     * @param bindCardSerial 绑卡流水号
     * @return 绑卡记录
     */
    public BindCardRecord findByChannelAndCuidAndBindCardSerial(String channel, String cuid, String bindCardSerial) {
        return bindCardRecordRepository.findByChannelAndCuidAndBindCardSerial(channel, cuid, bindCardSerial);
    }


    /**
     * 根据银行卡号获取银行卡信息
     * 说明：查询客户中心
     *
     * @param bankCardNo 银行卡号
     * @return 银行卡信息
     */
    public CardBO getCardByBankCardNo(String bankCardNo) {
        //根据卡号获取银行卡信息
        ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getCustomerCenterDelegator();
        return customerCenterDelegator.getCardInfoByCardNo(bankCardNo);
    }

    /**
     * 根据银行卡号获取银行卡信息
     * 说明：查询客户中心
     *
     * @param bankCardNo 银行卡号
     * @return 银行卡信息
     */
    public String getCardIdByBankCardNo(String bankCardNo) {
        //根据卡号获取银行卡信息
        ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getCustomerCenterDelegator();
        return Optional.ofNullable(customerCenterDelegator.getCardInfoByCardNo(bankCardNo))
                .map(CardBO::getCardId)
                .orElse(null);
    }

    /**
     * 获取银行名称
     *
     * @param bank    资方
     * @param assetId 资金包
     * @return 银行名称
     */
    public String getBankName(String bank, String assetId) {
        IFundConfigDelegator fundConfigDelegator = delegatorFactory.getDelegator(IFundConfigDelegator.class);
        FundConfigFundPartnerBO fundPartnerConfig = fundConfigDelegator.getFundPartnerConfig(bank, assetId);
        if (fundPartnerConfig != null) {
            return fundPartnerConfig.getBankName();
        }
        return null;
    }

    /**
     * 根据渠道和渠道用户ID查询绑卡记录
     *
     * @param channel       渠道
     * @param cuid          渠道用户ID
     * @param bindCardScene 绑卡场景（为空，则不过滤场景）
     * @param signStatus    绑卡状态（为空，则不过滤状态）
     * @return 绑卡记录
     */
    public List<BindCardRecord> findByChannelAndCuid(String channel, String cuid,
                                                     BindCardScene bindCardScene, SignStatus signStatus) {
        return bindCardRecordRepository.findByChannelAndCuid(channel, cuid, bindCardScene, signStatus);
    }
}
