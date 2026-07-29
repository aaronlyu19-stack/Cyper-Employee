package cn.caijiajia.customercenter.card.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.base.enums.datamove.AllCardChannelEnums;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.util.ObjectFieldsCompareUtil;
import cn.caijiajia.customercenter.base.util.ThreadPoolUtil;
import cn.caijiajia.customercenter.card.bo.UserCountBo;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.repository.CardBackupRepo;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.customer.configuration.CustomerSwitchConfigs;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * card 输入项相关处理服务类
 *
 * @author 黄昊
 * @date 2024/5/16 1:40 PM
 */
@Service
@Slf4j
public class InputItemService {

    @Resource
    private CardRepo cardRepo;

    @Resource
    private CardBackupRepo cardBackupRepo;

    @Autowired
    private CardService cardService;

    @Autowired
    private CardConfigs configs;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private CustomerSwitchConfigs switchConfigs;

    private static final String CARD_INPUT_ITEM_COMPARE_ERROR = "CARD_INPUT_ITEM_COMPARE_ERROR";

    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(50, 102400);


    /**
     * 查询出当前uid绑定的卡，被其他用户绑定的 最大注销用户/活跃用户数
     *
     * @param uid 用户id
     * @return 当前uid绑定的卡，被其他用户绑定的 最大注销用户/活跃用户数
     */
    public UserCountBo userCountByIdBankCardNumber(String uid) {
        List<Card> cards = cardRepo.getAllCardByUid(uid);
        if (cards.isEmpty()) {
            return new UserCountBo();
        }
        Map<String, UserCountBo> map = new HashMap<>();
        for (Card card : cards) {
            List<Card> cardByCardNo = cardRepo.getCardByCardNoNotCurrUid(card.getCardNo(), card.getUid());
            if (CollectionUtils.isNotEmpty(cardByCardNo)) {
                AtomicInteger closedCnt = new AtomicInteger();
                AtomicInteger normalCnt = new AtomicInteger();
                cardByCardNo.forEach(card1 -> {
                    try {
                        UserVo userVo = userFeignClient.getUserInfo(card1.getUid());
                        if (switchConfigs.getUserStatusVerify() == 1) {
                            // 活跃用户
                            if (BooleanUtils.isTrue(userVo.getUserAvailable())) {
                                normalCnt.addAndGet(1);
                            }
                            // 注销用户
                            if (BooleanUtils.isFalse(userVo.getUserAvailable())) {
                                closedCnt.addAndGet(1);
                            }
                        } else {
                            // 活跃用户
                            if (Objects.isNull(userVo.getStatus()) || Meta.Status.NO_PASSWORD.equals(userVo.getStatus())) {
                                normalCnt.addAndGet(1);
                            }
                            // 注销用户
                            if (Objects.nonNull(userVo.getStatus()) && (Meta.Status.CLOSED.equals(userVo.getStatus()) || Meta.Status.CHANGE_MOBILE.equals(userVo.getStatus()))) {
                                closedCnt.addAndGet(1);
                            }
                        }
                    } catch (Exception e) {
                        log.info("userCountByIdBankCardNumber err:", e);
                    }
                });
                // 保存当前卡号的注销/活跃用户数
                UserCountBo userCountBo = new UserCountBo();
                userCountBo.setNormalCount(normalCnt.get());
                userCountBo.setClosedCount(closedCnt.get());
                map.put(card.getCardNo(), userCountBo);

            }
        }
        // 统计出单张卡，最大的正常用户数、注销用户数
        UserCountBo maxUserCountBo = new UserCountBo();
        if (MapUtils.isNotEmpty(map)) {
            Collection<UserCountBo> values = map.values();
            maxUserCountBo.setNormalCount(values.stream()
                    .mapToInt(UserCountBo::getNormalCount)
                    .max()
                    .orElse(0));
            maxUserCountBo.setClosedCount(values.stream()
                    .mapToInt(UserCountBo::getClosedCount)
                    .max()
                    .orElse(0));
        }
        return maxUserCountBo;
    }

    /**
     * 老card迁移，根据uid等参数获取卡列表（只做输入项用）
     *
     * @param uid       用户id
     * @param functions 绑定渠道
     * @param cardTypes 卡类型
     * @param allStatus 状态
     * @param withPre   是否查询预绑卡
     * @param isQueryAllCard 是否查询所有卡(包括非本人卡)
     * @return 卡列表信息
     */
    public CardsWrapper getCardsByUid(String uid, Function[] functions, CardType[] cardTypes, Boolean allStatus, boolean withPre, Boolean isQueryAllCard) {
        // 转换渠道信息
        List<String> bindChannelList = Lists.newArrayList();
        if (functions != null && functions.length > 0) {
            bindChannelList = Arrays.stream(functions).map(function -> {
                if (Function.BALANCE_TRANSFER.equals(function)) {
                    return AllCardChannelEnums.HB.name();
                } else {
                    return function.name();
                }
            }).collect(Collectors.toList());
        }
        // 转换查询卡类型
        List<String> cardTypeList = Lists.newArrayList();
        if (cardTypes != null && cardTypes.length > 0) {
            cardTypeList = Arrays.stream(cardTypes).map(CardType::name).collect(Collectors.toList());
        }
        List<CardWrapperResp> data = cardService.getCardByUid(uid, null, bindChannelList, cardTypeList, withPre,isQueryAllCard);
        List<CardVo> cards = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(data)) {
            data.forEach(card -> cards.add(convertCardVo(card)));
        }
        if (1 == configs.getCardsInputItemCompareSwitch()) {
            executorService.execute(() -> {
                dataCompare(cards, uid, functions, cardTypes, allStatus, withPre);
            });
        }

        return CardsWrapper.builder()
                .cards(cards)
                .build();
    }

    /**
     * 根据uid等参数获取卡列表输入项 新老调用结果比对
     *
     * @param ccCards   新客户中心数据结果
     * @param functions 绑定渠道
     * @param cardTypes 卡类型
     * @param allStatus 状态
     * @param withPre   是否查询预绑卡
     */
    private void dataCompare(List<CardVo> ccCards, String uid, Function[] functions, CardType[] cardTypes, Boolean allStatus, boolean withPre) {

        log.info("进入根据uid等参数获取卡列表输入项比对逻辑:{}", uid);
        CardsWrapper cardsWrapper = cardFeignClient.getCards(uid, functions, cardTypes, allStatus, withPre);
        List<CardVo> cardCards = Objects.nonNull(cardsWrapper) ? cardsWrapper.getCards() : Lists.newArrayList();
        if (cardCards.size() != ccCards.size()) {
            log.error(CARD_INPUT_ITEM_COMPARE_ERROR + "根据uid等参数获取卡列表输入项比对条数不一致：{},{},{}", cardCards.size(), ccCards.size(), uid);
        }
        if (CollectionUtils.isEmpty(cardCards)) {
            return;
        }

        Set<String> excludeFields = Sets.newHashSet("cardPic", "fundttCardId", "fundttBankCode", "bindStatus", "updatedAt", "createdAt", "fromAppName");
        ccCards.forEach(ccCardVo -> {
            CardVo originalCardVo = cardCards.stream().filter(cardVo -> cardVo.getCardId().equals(ccCardVo.getCardId())).findFirst().orElse(null);
            if (Objects.isNull(originalCardVo)) {
                log.error(CARD_INPUT_ITEM_COMPARE_ERROR + "根据uid等参数获取卡列表输入项客户中心存在原card不存在,{},{}", ccCardVo.getCardId(), uid);
            }
            String result = ObjectFieldsCompareUtil.fieldsEquals(originalCardVo, ccCardVo, excludeFields);
            if (StringUtils.isNotBlank(result)) {
                log.error(CARD_INPUT_ITEM_COMPARE_ERROR + "根据uid等参数获取卡列表输入项字段不一致,{},{},{}", result, ccCardVo.getCardId(), uid);
            }
        });
    }

    /**
     * 将客户中心返回对象转换成card返回对象
     *
     * @param resp 客户中心查询卡返回对象
     * @return card返回对象
     */
    private CardVo convertCardVo(CardWrapperResp resp) {
        CardVo cardVo = new CardVo();
        cn.caijiajia.customercenter.base.vo.CardVo card = resp.getCardVo();
        List<Function> functions = channelConvertFunctions(card.getBindChannels());
        cardVo.setCardId(card.getCardId());
        cardVo.setCardNo(card.getCardNo());
        cardVo.setCreditLimit(card.getCreditCardLimit());
        cardVo.setCreditDueDate(card.getCreditCardDueDate());
        cardVo.setFunctions(functions);
        cardVo.setMobile(card.getMobile());
        cardVo.setRepaymentDay(card.getCreditCardDueDate());
        cardVo.setUid(card.getUid());
        cardVo.setUname(card.getName());
        cardVo.setCertificateType(card.getCertificateType());
        cardVo.setCertificateNo(card.getCertificateNo());
        cardVo.setCreatedAt(card.getCreatedAt());
        cardVo.setUpdatedAt(card.getUpdatedAt());
        cardVo.setFromAppName(card.getDataSource());
        cardVo.setBankName(card.getBankName());
        cardVo.setCardBin(card.getCardBin());
        cardVo.setCardName(card.getCardName());
        cardVo.setCardType(CardType.valueOf(card.getCardType()));
        cardVo.setLength(card.getLength());
        cardVo.setUnipayBankCode(card.getUnipayBankCode());
        cardVo.setSupernetBankNo(card.getSupernetBankNo());
        cardVo.setSupernetBankCode(card.getSupernetBankCode());
        cardVo.setBaofuBankCode(card.getBaofuBankCode());
        return cardVo;
    }

    /**
     * 客户中心中落存的绑定渠道转card中渠道
     *
     * @param bindChannels 客户中心渠道信息
     * @return card中渠道信息
     */
    private List<Function> channelConvertFunctions(List<String> bindChannels) {
        List<Function> functions = Lists.newArrayList();
        if (CollectionUtils.isEmpty(bindChannels)) {
            return functions;
        }
        bindChannels.forEach(channel -> {
            if (AllCardChannelEnums.HB.name().equals(channel)) {
                functions.add(Function.BALANCE_TRANSFER);
            } else {
                functions.add(Function.valueOf(channel));
            }
        });
        return functions;
    }

    /**
     * 调用客户中心根据cardNo等信息获取卡信息
     *
     * @param cardNo         卡号
     * @param uid            用户id
     * @param withPre        是否查询预绑卡
     * @param withClosedUser 是否查询注销用户
     * @return 卡信息
     */
    public CardWrapper getCardByCardNo(String cardNo, String uid, Boolean withPre, Boolean withClosedUser) {
        ResponseData<CardWrapperResp> resp = cardService.queryCardByCardNo(cardNo, uid, null, withPre, withClosedUser);
        CardWrapper.CardWrapperBuilder builder = CardWrapper.builder();
        if (resp.isFail()) {
            return builder.build();
        }
        CardWrapperResp data = resp.getData();
        if (Objects.isNull(data) || Objects.isNull(data.getCardVo())) {
            return builder.build();
        }
        CardVo cardVo = convertCardVo(data);
        return builder
                .card(cardVo)
                .build();
    }
}
