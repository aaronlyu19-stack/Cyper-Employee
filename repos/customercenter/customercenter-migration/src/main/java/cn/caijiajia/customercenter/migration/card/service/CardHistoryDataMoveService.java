package cn.caijiajia.customercenter.migration.card.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.customercenter.base.enums.datamove.AllCardChannelEnums;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.po.CardBackup;
import cn.caijiajia.customercenter.card.po.CardChannel;
import cn.caijiajia.customercenter.card.repository.CardBackupRepo;
import cn.caijiajia.customercenter.card.repository.CardChannelRepo;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.migration.bo.card.CardBo;
import cn.caijiajia.customercenter.migration.card.po.CardTransLog;
import cn.caijiajia.customercenter.migration.card.po.OriginalCard;
import cn.caijiajia.customercenter.migration.card.po.OriginalCardBin;
import cn.caijiajia.customercenter.migration.card.repository.CardTransLogRepo;
import cn.caijiajia.customercenter.migration.card.repository.CardUserRepo;
import cn.caijiajia.customercenter.migration.card.repository.OriginalCardBinRepo;
import cn.caijiajia.customercenter.migration.card.repository.OriginalCardRepo;
import cn.caijiajia.customercenter.migration.enums.DataOperationEnums;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.po.User;
import cn.caijiajia.customercenter.migration.personas.po.UserDel;
import cn.caijiajia.customercenter.migration.personas.repository.UserDelRepo;
import cn.caijiajia.customercenter.migration.personas.repository.UserRepo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.util.ObjectCompareUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 卡历史数据迁移 数据来源：card.card
 *
 * @author 黄昊
 * @date 2024/6/24 7:14 PM
 */
@Service
@Slf4j
public class CardHistoryDataMoveService implements IDataSynHandle<OriginalCard> {

    @Resource
    private OriginalCardRepo originalCardRepo;

    @Resource
    private CardRepo cardRepo;

    @Resource
    private CardChannelRepo cardChannelRepo;

    @Resource
    private CardTransLogRepo cardTransLogRepo;

    @Resource
    private UserRepo userRepo;

    @Resource
    private UserDelRepo userDelRepo;

    @Resource
    private CardBackupRepo cardBackupRepo;

    @Resource
    private CardUserRepo cardUserRepo;

    @Resource
    private OriginalCardBinRepo originalCardBinRepo;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private CardService cardService;

    @Resource
    private CardHistoryDataMoveService proxy;

    @Resource
    private DistributedLock distributedLock;

    private static final String ADD_FUNCTION = "ADD_FUNCTION";


    @Override
    public List<OriginalCard> fetchDataByPk(IncrementDataSynTask task) {
        // 查询对应的源数据
        OriginalCard card = null;
        if (!DataOperationEnums.DELETE.name().equals(task.getDataOperationType()) && !"CARD_ID".equals(task.getDataPkType())) {
            card = originalCardRepo.findByPrimaryKey(Integer.valueOf(task.getDataPk()));
        }
        return Objects.nonNull(card) ? Lists.newArrayList(card) : new ArrayList<>();
    }

    @Override
    public List<OriginalCard> fetchData(Long minId, Long maxId) {
        if (Objects.isNull(minId) || Objects.isNull(maxId) || minId > maxId) {
            return new ArrayList<>();
        }
        // 查询card原表数据
        return originalCardRepo.findMoveData(minId, maxId);
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = SkipSynException.class, propagation = Propagation.REQUIRES_NEW)
    public boolean synData(OriginalCard data) throws SkipSynException {

        // 查询用户信息是否删除
        UserDel userDeal = userDelRepo.getUserDel(data.getUid());
        if (Objects.nonNull(userDeal)) {
            // 如果删除了，则直接保存进备份信息表
            saveClosedUserBackupData(data, userDeal);
        } else {

            // 保存卡信息
            saveCardData(data);

            // 保存绑定渠道信息
            saveCardChannelData(data);
        }
        return true;
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = SkipSynException.class, propagation = Propagation.REQUIRES_NEW)
    @Override
    public boolean synIncrementData(OriginalCard data, String operationType) {
        distributedLock.lock(CardService.CARD_OPERATE_KEY + data.getUid() + data.getCardNo());
        try {
            // 如果是插入或者更新，则查询新客户中心中是否已存在，不存在则新增，存在则修改
            Card card = cardRepo.getCardByCardNo(data.getCardNo(), data.getUid());
            if (Objects.isNull(card)) {
                // 插入
                this.synData(data);
            } else {
                // 判断cardid是否一致，如果cardid不一致，代表当前卡是预绑卡先插入的，不一致的话需要先删除原有的预绑卡数据，再重新插入
                if (data.getCardId().equals(card.getCardId()) && StringUtils.isNotBlank(card.getCustomerNo())) {
                    // 更新卡信息
                    updateCardData(data, card);

                    // 更新渠道信息
                    updateCardChannelData(data);
                } else {
                    // 先删除，再重新插入
                    log.info("cardid不一致，预绑卡cardid:{},卡cardid:{}", card.getCardId(), data.getCardId());
                    // 删除预绑定卡数据
                    cardRepo.deleteByCardid(card.getCardId());

                    // 删除该卡对应的绑定渠道信息
                    cardChannelRepo.deleteByCardid(card.getCardId());

                    this.synData(data);
                }
            }
            return true;
        } finally {
            distributedLock.unlock(CardService.CARD_OPERATE_KEY + data.getUid() + data.getCardNo());
        }
    }

    @Override
    public boolean deleteData(String dataTable, String dataPkType, String dataPk) throws SkipSynException {

        // 删除对应卡信息
        cardRepo.deleteByCardId(dataPk);

        // 删除绑定关系
        cardChannelRepo.deleteByCardId(dataPk);

        return true;
    }

    @Override
    public boolean compareData(OriginalCard data, String pkType, Object pk) {

        if (dataNullCompare(data, pkType, pk)) {
            return true;
        }

        // 根据uid+cardNo 查询卡信息
        List<Card> cards = cardRepo.getCardsByCardNo(data.getCardNo(), data.getUid());

        // 判断当前用户是否是已注销用户
        UserDel userDeal = userDelRepo.getUserDel(data.getUid());
        if (Objects.nonNull(userDeal)) {
            if (CollectionUtils.isNotEmpty(cards)) {
                throw CompareException.of("card:用户已注销，卡数据应入备份表");
            }
            if (CollectionUtils.isEmpty(cards)) {
                return true;
            }
        }

        // 数量比对
        numberCompare(cards, "card:");
        Card card = cards.get(0);

        //逐字段比对
        fieldCompare(data, card);

        // 代码逻辑比对
        apiRespCompare(data);

        // 当前卡是在card系统，所以应当有客户号
        if (StringUtils.isBlank(card.getCustomerNo())) {
            throw CompareException.of("card:字段比对通过，实名客户号为空");
        }
        return true;
    }

    private boolean dataNullCompare(OriginalCard data, String pkType, Object pk) {
        if (Objects.isNull(data)) {
            if ("CARD_ID".equals(pkType) && Objects.nonNull(pk)) {
                // 证明是删除。对比原表新表都没有即可
                String cardId = String.valueOf(pk);
                // 查询表中是否存在，如果存在，则有异常
                Card card = cardRepo.getCardByCardId(cardId);
                if (Objects.nonNull(card)) {
                    throw CompareException.of("原数据已删除，客户中心存在：" + cardId);
                } else {
                    return true;
                }
            }
            throw SkipSynException.of("原数据不存在，跳过比对");
        }
        return false;
    }

    /**
     * 代码逻辑比对
     *
     * @param data 卡表数据
     */
    private void apiRespCompare(OriginalCard data) {

        // 查询card系统
        CardBo card = selectCardByCardId(data);

        CardVo originalCardVo = conertCardVo(card);

        // 根据cardid查询客户中心卡数据
        CardWrapperResp cardWrapperResp = cardService.getCardByCardId(data.getCardId());
        CardVo ccCardVo = ccCardRespConertCardVo(cardWrapperResp);

        // 逐字段比对
        Set<String> excludeFields;
        if (StringUtils.isBlank(originalCardVo.getUid())) {
            excludeFields = Sets.newHashSet("cardPic", "functions", "fundttCardId", "fundttBankCode", "bindStatus", "updatedAt", "uid", "createdAt", "fromAppName");
        } else {
            excludeFields = Sets.newHashSet("cardPic", "functions", "fundttCardId", "fundttBankCode", "bindStatus", "updatedAt", "createdAt", "fromAppName");
        }

        String result = ObjectCompareUtil.fieldsEquals(originalCardVo, ccCardVo, excludeFields);
        if (StringUtils.isNotBlank(result)) {
            log.info("业务逻辑返回结果比对不通过,origin:{},cc:{}", JSON.toJSONString(originalCardVo), JSON.toJSONString(ccCardVo));
            throw CompareException.of("业务逻辑返回结果比对不通过：" + result);
        }

        //  绑定渠道比对
        List<Function> diffFunctions = Stream.concat(originalCardVo.getFunctions().stream(), ccCardVo.getFunctions().stream())
                .collect(Collectors.groupingBy(e -> e, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() == 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(diffFunctions)) {
            log.info("业务逻辑返回结果(渠道)比对不通过，origin:{},cc:{}", originalCardVo.getFunctions(), ccCardVo.getFunctions());
            throw CompareException.of("业务逻辑返回结果(渠道)比对不通过，origin:" + JSON.toJSONString(originalCardVo.getFunctions()) + "cc:" + JSON.toJSONString(ccCardVo.getFunctions()));
        }
    }


    @Override
    public boolean dataRepair(OriginalCard data, String dataPkType, String dataPk, String errMsg) {

        if (Objects.isNull(data) && errMsg.contains("原数据已删除，客户中心存在") && "CARD_ID".equals(dataPkType)) {
            proxy.deleteData(null, dataPkType, dataPk);
        }

        if (dataNullCompare(data, dataPkType, dataPk)) {
            return true;
        }
        // 特殊修复处理
        if (errMsg.contains("card.cardChannel:HB目标表存在多条")) {
            // 删除客户中心中渠道信息，后续重新做同步操作
            cardChannelRepo.deleteByCardId(data.getCardId());
        }
        if (errMsg.contains("card:用户已注销，卡数据应入备份表")) {
            boolean success = proxy.handleCloseUserRepair(data);
            if (success) {
                return true;
            }
        }

        // 走增量同步数据重新同步一次
        proxy.synIncrementData(data, null);

        // 同步完成，重新对数
        compareData(data, null, null);

        return true;
    }

    /**
     * 处理用户已注销数据修复
     *
     * @param data 原卡数据
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = SkipSynException.class, propagation = Propagation.REQUIRES_NEW)
    public boolean handleCloseUserRepair(OriginalCard data) {
        // 查询用户信息是否删除
        UserDel userDeal = userDelRepo.getUserDel(data.getUid());
        if (Objects.nonNull(userDeal)) {
            // 如果删除了，则直接保存进备份信息表
            saveClosedUserBackupData(data, userDeal);
        }
        cardRepo.deleteByCardid(data.getCardId());

        cardChannelRepo.deleteByCardId(data.getCardId());

        return true;
    }

    /**
     * 客户中心根据cardId查询出来的卡转换成cardVo
     *
     * @param cardWrapperResp 客户中心card查询返回
     * @return CardVo
     */
    private CardVo ccCardRespConertCardVo(CardWrapperResp cardWrapperResp) {
        if (cardWrapperResp == null) {
            return null;
        }
        cn.caijiajia.customercenter.base.vo.CardVo ccCardVo = cardWrapperResp.getCardVo();
        CardVo cardVo = new CardVo();
        cardVo.setBankName(ccCardVo.getBankName());
        cardVo.setCardBin(ccCardVo.getCardBin());
        cardVo.setCardId(ccCardVo.getCardId());
        cardVo.setCardName(ccCardVo.getCardName());
        cardVo.setCardNo(ccCardVo.getCardNo());
        cardVo.setCardType(CardType.valueOf(ccCardVo.getCardType()));
        cardVo.setCertificateNo(ccCardVo.getCertificateNo());
        cardVo.setCertificateType(ccCardVo.getCertificateType());
        cardVo.setCreditLimit(ccCardVo.getCreditCardLimit());
        cardVo.setCreditDueDate(ccCardVo.getCreditCardDueDate());
        cardVo.setFunctions(channelConvertFunctions(ccCardVo.getBindChannels()));
        cardVo.setLength(ccCardVo.getLength());
        cardVo.setMobile(ccCardVo.getMobile());
        cardVo.setRepaymentDay(ccCardVo.getCreditCardDueDate());
        cardVo.setUid(ccCardVo.getUid());
        cardVo.setUname(ccCardVo.getName());
        cardVo.setUnipayBankCode(ccCardVo.getUnipayBankCode());
        cardVo.setSupernetBankCode(ccCardVo.getSupernetBankCode());
        cardVo.setSupernetBankNo(ccCardVo.getSupernetBankNo());
        cardVo.setBaofuBankCode(ccCardVo.getBaofuBankCode());
        cardVo.setCreatedAt(ccCardVo.getCreatedAt());
        cardVo.setUpdatedAt(ccCardVo.getUpdatedAt());
        cardVo.setFromAppName(ccCardVo.getDataSource());
        //cardVo.setBindStatus(card.getBindStatus());
        //cardVo.setCardPic(card.getCardPic());
        //cardVo.setFundttBankCode(card.getCardBin().getFundttBankCode());
        //cardVo.setFundttCardId(card.getFundttCardId());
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
     * 转换cardId查询卡信息返回
     *
     * @param card 原card查询出的card信息
     * @return 转换后的card信息
     */
    private CardVo conertCardVo(CardBo card) {
        if (card == null) {
            return null;
        }
        CardVo cardVo = new CardVo();
        OriginalCardBin cardBin = Objects.nonNull(card.getCardBin()) ? card.getCardBin() : new OriginalCardBin();
        cn.caijiajia.customercenter.migration.card.po.User user = Objects.nonNull(card.getUser()) ? card.getUser() : new cn.caijiajia.customercenter.migration.card.po.User();
        cardVo.setBankName(cardBin.getBankName());
        cardVo.setCardBin(cardBin.getCardBin());
        cardVo.setCardId(card.getCardId());
        cardVo.setCardName(cardBin.getCardName());
        cardVo.setCardNo(card.getCardNo());
        cardVo.setCardPic(card.getCardPic());
        cardVo.setCardType(card.getCardType());
        cardVo.setCertificateNo(user.getCertificateNo());
        cardVo.setCertificateType(user.getCertificateType());
        cardVo.setCreditLimit(card.getCreditcardLimit());
        cardVo.setCreditDueDate(card.getCreditcardDueDate());
        cardVo.setBindStatus(card.getBindStatus());
        cardVo.setFunctions(convertFunctions(card.getFunctions()));
        cardVo.setFundttBankCode(cardBin.getFundttBankCode());
        cardVo.setFundttCardId(card.getFundttCardId());
        cardVo.setLength(cardBin.getLength());
        cardVo.setMobile(card.getMobile());
        cardVo.setRepaymentDay(card.getCreditcardDueDate());
        cardVo.setUid(user.getUid());
        cardVo.setUname(user.getName());
        cardVo.setUnipayBankCode(cardBin.getUnipayBankCode());
        cardVo.setSupernetBankCode(cardBin.getSupernetBankCode());
        cardVo.setSupernetBankNo(cardBin.getSupernetBankNo());
        cardVo.setBaofuBankCode(cardBin.getBaofuBankCode());
        cardVo.setCreatedAt(card.getCreatedAt());
        cardVo.setUpdatedAt(card.getUpdatedAt());
        cardVo.setFromAppName(card.getFromAppName());
        return cardVo;
    }

    /**
     * 原card系统by cardId查询卡逻辑
     *
     * @param data 原card
     * @return 等价于card系统的返回
     */
    private CardBo selectCardByCardId(OriginalCard data) {

        // 查询card中的cardBin
        OriginalCardBin originalCardBin = originalCardBinRepo.getCardBin(data.getCardBin(), data.getCardNo().length());

        // 查询user信息
        cn.caijiajia.customercenter.migration.card.po.User user = cardUserRepo.getUserByUid(data.getUid());

        CardBo cardBo = modelMapper.map(data, CardBo.class);
        cardBo.setCardBin(originalCardBin);
        cardBo.setUser(user);
        return cardBo;
    }

    /**
     * 逐字段比对
     *
     * @param data 原card数据
     * @param card 客户中心卡数据
     */
    private void fieldCompare(OriginalCard data, Card card) {
        // uid比对
        compare(data.getUid(), card.getUid(), "uid不一致");
        // cardId比对
        compare(data.getCardId(), card.getCardId(), "cardId不一致");
        // cardType比对
        compare(data.getCardType(), card.getCardType(), "cardType不一致");
        // 手机号比对
        compare(data.getMobile(), card.getMobile(), "mobile不一致");
        // cardBin比对
        compare(data.getCardBin(), card.getCardBin(), "cardBin不一致");
        // creditCardLimit 比对
        compare(data.getCreditcardLimit(), card.getCreditCardLimit(), "creditCardLimit不一致");
        // creditCardDueDate比对
        compare(data.getCreditcardDueDate(), card.getCreditCardDueDate(), "creditCardDueDate不一致");
        // dataSource比对
//        compare(data.getFromAppName(), card.getDataSource(), "dataSource不一致");

        // 根据uid查询用户实名的身份证号和姓名，比对姓名
        cn.caijiajia.customercenter.migration.card.po.User cardUser = cardUserRepo.getUserByUid(data.getUid());
        if (Objects.nonNull(cardUser)) {
            compare(cardUser.getName(), card.getName(), "用户姓名不一致");
            compare(cardUser.getCertificateNo(), card.getCertificateNo(), "身份证号不一致");
        }

        // 渠道比对
        List<String> cardBindChannels = convert(data.getFunctions());
        if (CollectionUtils.isEmpty(cardBindChannels)) {
            return;
        }
        cardBindChannels.forEach(channel -> {
            // 根据cardId和channel查询渠道信息
            List<CardChannel> cardChannels = cardChannelRepo.getCardChannels(channel, data.getCardId(), data.getUid());
            // 数量比对
            numberCompare(cardChannels, "card.cardChannel:" + channel);
        });

    }

    /**
     * 更新渠道绑定信息
     *
     * @param data 需要更新绑定渠道的卡信息
     */
    private void updateCardChannelData(OriginalCard data) {

        // 获取绑定渠道信息
        List<String> cardBindChannels = convert(data.getFunctions());

        // 如果获取到的绑定渠道为空，则说明对应的绑定渠道都解绑了，需要将表中绑定关系置为失效，同理如果cc中存在的绑定渠道在cardBindChannels不存在，也需要改成失效,如果cardBindChannels有，但是CardChannel没有则新增
        List<CardChannel> cardChannels = cardChannelRepo.getCardChannelsWithAllStatus(data.getCardId());
        if (CollectionUtils.isEmpty(cardChannels) && CollectionUtils.isEmpty(cardBindChannels)) {
            return;
        }
        if (CollectionUtils.isEmpty(cardChannels) && CollectionUtils.isNotEmpty(cardBindChannels)) {
            cardBindChannels.forEach(cardBindChannel -> this.saveBindChannel(data, cardBindChannel));
            return;
        }
        if (CollectionUtils.isNotEmpty(cardChannels) && CollectionUtils.isEmpty(cardBindChannels)) {
            cardChannels.forEach(cardChannel -> {
                cardChannel.setValid(false);
                cardChannelRepo.updateByPrimaryKey(cardChannel);
            });
            return;
        }

        // 如果二者都不为空，分三种情况：1.两者共有且客户中心绑定可用状态为false。2.源卡数据有客户中心没有的，3.源卡数据没有客户中心有的
        // 1.源卡数据没有客户中心有的
        List<CardChannel> ccCardHave = cardChannels.stream().filter(cardChannel -> !cardBindChannels.contains(cardChannel.getBindChannel())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ccCardHave)) {
            ccCardHave.forEach(cardChannel -> {
                cardChannel.setValid(false);
                cardChannel.setUpdatedAt(data.getUpdatedAt());
                cardChannelRepo.updateByPrimaryKey(cardChannel);
            });
        }
        // 2.源卡数据有客户中心没有的
        List<String> ccCardChannels = cardChannels.stream().map(CardChannel::getBindChannel).collect(Collectors.toList());
        List<String> originalCardHave = cardBindChannels.stream().filter(cardBindChannel -> !ccCardChannels.contains(cardBindChannel)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(originalCardHave)) {
            originalCardHave.forEach(cardBindChannel -> this.saveBindChannel(data, cardBindChannel));
        }

        //3.两者共有且客户中心绑定可用状态为false
        List<CardChannel> commonHave = cardChannels.stream().filter(cardChannel -> !cardChannel.getValid() && cardBindChannels.contains(cardChannel.getBindChannel())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(commonHave)) {
            commonHave.forEach(cardChannel -> {
                cardChannel.setValid(true);
                cardChannel.setUpdatedAt(data.getUpdatedAt());
                cardChannelRepo.updateByPrimaryKey(cardChannel);
            });
        }
    }

    /**
     * 更新卡信息
     *
     * @param originalCard card系统中的数据
     * @param card         已迁移过来的客户中心中的卡
     */
    private void updateCardData(OriginalCard originalCard, Card card) {
        card.setMobile(originalCard.getMobile());
        card.setCreditCardLimit(originalCard.getCreditcardLimit());
        card.setCreditCardDueDate(originalCard.getCreditcardDueDate());
        card.setDataSource(originalCard.getFromAppName());
        card.setUpdatedAt(originalCard.getUpdatedAt());
        card.setCreatedAt(originalCard.getCreatedAt());
        cn.caijiajia.customercenter.migration.card.po.User cardUser = cardUserRepo.getUserByUid(originalCard.getUid());
        if (Objects.nonNull(cardUser)) {
            card.setName(cardUser.getName());
            card.setCertificateNo(cardUser.getCertificateNo());
        }
        // 查询用户的实名信息（此处的卡应当是必然有实名信息的，如果查不到实名信息要怎么处理？）
        User user = userRepo.getUser(originalCard.getUid());
        if (Objects.nonNull(user)) {
            card.setCustomerNo(user.getCustomerNo());
        }
        cardRepo.updateByPrimaryKey(card);
    }

    /**
     * 保存卡信息到备份信息表
     *
     * @param data 源卡信息
     */
    private void saveClosedUserBackupData(OriginalCard data, UserDel userDeal) {

        // 查询备份信息是否存在，如果存在则不用再次存储
        CardBackup backup = cardBackupRepo.findByCardId(data.getCardId());
        if (Objects.nonNull(backup)) {
            return;
        }

        CardBackup cardBackup = new CardBackup();
        cardBackup.setUid(data.getUid());
        cardBackup.setCardId(data.getCardId());
        cardBackup.setCardNo(data.getCardNo());
        cardBackup.setCardType(data.getCardType());
        List<String> cardBindChannels = convert(data.getFunctions());
        if (CollectionUtils.isNotEmpty(cardBindChannels)) {
            cardBackup.setBindChannels(String.join(",", cardBindChannels));
        }
        cardBackup.setMobile(data.getMobile());
        cardBackup.setCardBin(data.getCardBin());
        cardBackup.setClosedAt(userDeal.getCreatedAt());
        cardBackup.setCreditCardLimit(data.getCreditcardLimit());
        cardBackup.setCreditCardDueDate(data.getCreditcardDueDate());
        cardBackup.setDataSource(data.getFromAppName());
        cardBackup.setCreatedAt(new Date());
        cardBackup.setUpdatedAt(new Date());
        cardBackupRepo.save(cardBackup);
    }

    /**
     * 保存渠道映射信息
     *
     * @param originalCard 原始卡数据
     */
    private void saveCardChannelData(OriginalCard originalCard) {

        List<String> cardBindChannels = convert(originalCard.getFunctions());
        if (CollectionUtils.isEmpty(cardBindChannels)) {
            return;
        }
        cardBindChannels.forEach(cardBindChannel -> saveBindChannel(originalCard, cardBindChannel));
    }

    /**
     * 保存渠道信息
     *
     * @param originalCard    原始卡信息
     * @param cardBindChannel 绑定渠道
     */
    private void saveBindChannel(OriginalCard originalCard, String cardBindChannel) {
        //查询渠道是否存在，如果不存在则保存
        CardChannel cardChannel = new CardChannel();
        cardChannel.setCardId(originalCard.getCardId());
        cardChannel.setUid(originalCard.getUid());
        cardChannel.setBindChannel(cardBindChannel);
        // 此处迁移过来的数据都为true
        cardChannel.setValid(true);
        // 查询该渠道绑定时间
        CardTransLog cardTransLog = cardTransLogRepo.getCardTransLog(originalCard.getCardNo(), originalCard.getUid(), cardBindChannel, ADD_FUNCTION);
        if (Objects.nonNull(cardTransLog)) {
            cardChannel.setCreatedAt(cardTransLog.getCreatedAt());
            // 原表没有修改时间，将创建时间填入修改时间
            cardChannel.setUpdatedAt(cardTransLog.getCreatedAt());
        } else {
            cardChannel.setCreatedAt(originalCard.getUpdatedAt());
            // 原表没有修改时间，将创建时间填入修改时间
            cardChannel.setUpdatedAt(originalCard.getUpdatedAt());
        }

        cardChannelRepo.save(cardChannel);
    }

    /**
     * 保存卡信息
     *
     * @param originalCard 原始卡数据
     */
    private void saveCardData(OriginalCard originalCard) {
        Card card = new Card();
        card.setUid(originalCard.getUid());
        card.setCardId(originalCard.getCardId());
        card.setCardNo(originalCard.getCardNo());
        card.setCardType(originalCard.getCardType());
        card.setMobile(originalCard.getMobile());
        card.setCardBin(originalCard.getCardBin());
        card.setCreditCardLimit(originalCard.getCreditcardLimit());
        card.setCreditCardDueDate(originalCard.getCreditcardDueDate());
        card.setDataSource(originalCard.getFromAppName());
        card.setOwner(true);
        card.setCreatedAt(originalCard.getCreatedAt());
        card.setUpdatedAt(originalCard.getUpdatedAt());
        // 查询用户的实名信息（此处的卡应当是必然有实名信息的，如果查不到实名信息要怎么处理？）
        User user = userRepo.getUser(originalCard.getUid());
        if (Objects.nonNull(user)) {
            card.setCustomerNo(user.getCustomerNo());
        }
        // 从card.user取对应的身份证号和姓名
        cn.caijiajia.customercenter.migration.card.po.User cardUser = cardUserRepo.getUserByUid(originalCard.getUid());
        if (Objects.nonNull(cardUser)) {
            card.setName(cardUser.getName());
            card.setCertificateNo(cardUser.getCertificateNo());
            card.setCertificateType("1");
        }
        cardRepo.save(card);
    }

    /**
     * 将card中的funtions转换成对应枚举
     *
     * @param functions 表中的functions
     * @return 解析出来的枚举
     */
    private List<Function> convertFunctions(Long functions) {
        List<Function> functionList = Lists.newArrayList();
        //数据库中按位存储，0001还呗，0010拿铁，0100P2P，1000值得投
        if (functions != null) {
            if ((functions & 0x01) != 0x00) {
                functionList.add(Function.BALANCE_TRANSFER);
            }
            if ((functions & 0x02) != 0x00) {
                functionList.add(Function.FUNDTT);
            }
            if ((functions & 0x04) != 0x00) {
                functionList.add(Function.P2P);
            }
            if ((functions & 0x08) != 0x00) {
                functionList.add(Function.ZDT);
            }
            if ((functions & 0x10) != 0x00) {
                functionList.add(Function.PPD);
            }
            if ((functions & 0x20) != 0x00) {
                functionList.add(Function.TCJR);
            }
            if ((functions & 0x40) != 0x00) {
                functionList.add(Function.VIVO);
            }
            if ((functions & 0x80) != 0x00) {
                functionList.add(Function.BRYC);
            }
            if ((functions & 0x100) != 0x00) {
                functionList.add(Function.WYD);
            }
            if ((functions & 0x200) != 0x00) {
                functionList.add(Function.DDJR);
            }
            if ((functions & 0x400) != 0x00) {
                functionList.add(Function.ELMAPI);
            }
            if ((functions & 0x800) != 0x00) {
                functionList.add(Function.ZAXD);
            }
            if ((functions & 0x1000) != 0x00) {
                functionList.add(Function.JDJQ);
            }
            if ((functions & 0x2000) != 0x00) {
                functionList.add(Function.TCKJ);
            }
            if ((functions & 0x4000) != 0x00) {
                functionList.add(Function.TCFQ);
            }
            if ((functions & 0x8000) != 0x00) {
                functionList.add(Function.SKZX);
            }
            if ((functions & 0x10000) != 0x00) {
                functionList.add(Function.AQY);
            }
            if ((functions & 0x20000) != 0x00) {
                functionList.add(Function.FQL);
            }
            if ((functions & 0x40000) != 0x00) {
                functionList.add(Function.YQG);
            }
            if ((functions & 0x80000) != 0x00) {
                functionList.add(Function.XYKD);
            }
            if ((functions & 0x100000) != 0x00) {
                functionList.add(Function.DXM);
            }
            if ((functions & 0x200000) != 0x00) {
                functionList.add(Function.NWD);
            }
            if ((functions & 0x400000) != 0x00) {
                functionList.add(Function.YXH);
            }
            if ((functions & 0x800000) != 0x00) {
                functionList.add(Function.KSQB);
            }
            if ((functions & 0x1000000) != 0x00) {
                functionList.add(Function.MSXJ);
            }
            if ((functions & 0x2000000) != 0x00) {
                functionList.add(Function.HTJR);
            }
            if ((functions & 0x4000000) != 0x00) {
                functionList.add(Function.HELLO);
            }
            if ((functions & 0x8000000) != 0x00) {
                functionList.add(Function.RD_VIVO);
            }
            if ((functions & 0x10000000) != 0x00) {
                functionList.add(Function.KSJQ);
            }
            if ((functions & 0x20000000) != 0x00) {
                functionList.add(Function.JXH);
            }
            if ((functions & 0x40000000) != 0x00) {
                functionList.add(Function.LXJ);
            }
        }
        return functionList;
    }

    /**
     * 根据给定的按位功能标识转换为对应的渠道名称列表。
     * <p>
     * 数据库中功能标识按位存储，例如：
     * 0001 - 还呗
     * 0010 - 拿铁
     * 0100 - P2P
     * 1000 - 值得投
     * ...
     * 功能标识的每一位对应一个特定的渠道，通过与操作获取绑定渠道
     *
     * @param functions 长整型数值，表示按位组合的功能标识
     * @return 包含对应开启功能渠道名称的列表，如果无开启功能则返回空列表
     */
    public static List<String> convert(Long functions) {
        List<String> functionList = Lists.newArrayList();
        //数据库中按位存储，0001还呗，0010拿铁，0100P2P，1000值得投.....
        if (functions != null) {
            if ((functions & 0x01) != 0x00) {
                functionList.add(AllCardChannelEnums.HB.name());
            }
            if ((functions & 0x02) != 0x00) {
                functionList.add(AllCardChannelEnums.FUNDTT.name());
            }
            if ((functions & 0x04) != 0x00) {
                functionList.add(AllCardChannelEnums.P2P.name());
            }
            if ((functions & 0x08) != 0x00) {
                functionList.add(AllCardChannelEnums.ZDT.name());
            }
            if ((functions & 0x10) != 0x00) {
                functionList.add(AllCardChannelEnums.PPD.name());
            }
            if ((functions & 0x20) != 0x00) {
                functionList.add(AllCardChannelEnums.TCJR.name());
            }
            if ((functions & 0x40) != 0x00) {
                functionList.add(AllCardChannelEnums.VIVO.name());
            }
            if ((functions & 0x80) != 0x00) {
                functionList.add(AllCardChannelEnums.BRYC.name());
            }
            if ((functions & 0x100) != 0x00) {
                functionList.add(AllCardChannelEnums.WYD.name());
            }
            if ((functions & 0x200) != 0x00) {
                functionList.add(AllCardChannelEnums.DDJR.name());
            }
            if ((functions & 0x400) != 0x00) {
                functionList.add(AllCardChannelEnums.ELMAPI.name());
            }
            if ((functions & 0x800) != 0x00) {
                functionList.add(AllCardChannelEnums.ZAXD.name());
            }
            if ((functions & 0x1000) != 0x00) {
                functionList.add(AllCardChannelEnums.JDJQ.name());
            }
            if ((functions & 0x2000) != 0x00) {
                functionList.add(AllCardChannelEnums.TCKJ.name());
            }
            if ((functions & 0x4000) != 0x00) {
                functionList.add(AllCardChannelEnums.TCFQ.name());
            }
            if ((functions & 0x8000) != 0x00) {
                functionList.add(AllCardChannelEnums.SKZX.name());
            }
            if ((functions & 0x10000) != 0x00) {
                functionList.add(AllCardChannelEnums.AQY.name());
            }
            if ((functions & 0x20000) != 0x00) {
                functionList.add(AllCardChannelEnums.FQL.name());
            }
            if ((functions & 0x40000) != 0x00) {
                functionList.add(AllCardChannelEnums.YQG.name());
            }
            if ((functions & 0x80000) != 0x00) {
                functionList.add(AllCardChannelEnums.XYKD.name());
            }
            if ((functions & 0x100000) != 0x00) {
                functionList.add(AllCardChannelEnums.DXM.name());
            }
            if ((functions & 0x200000) != 0x00) {
                functionList.add(AllCardChannelEnums.NWD.name());
            }
            if ((functions & 0x400000) != 0x00) {
                functionList.add(AllCardChannelEnums.YXH.name());
            }
            if ((functions & 0x800000) != 0x00) {
                functionList.add(AllCardChannelEnums.KSQB.name());
            }
            if ((functions & 0x1000000) != 0x00) {
                functionList.add(AllCardChannelEnums.MSXJ.name());
            }
            if ((functions & 0x2000000) != 0x00) {
                functionList.add(AllCardChannelEnums.HTJR.name());
            }
            if ((functions & 0x4000000) != 0x00) {
                functionList.add(AllCardChannelEnums.HELLO.name());
            }
            if ((functions & 0x8000000) != 0x00) {
                functionList.add(AllCardChannelEnums.RD_VIVO.name());
            }
            if ((functions & 0x10000000) != 0x00) {
                functionList.add(AllCardChannelEnums.KSJQ.name());
            }
            if ((functions & 0x20000000) != 0x00) {
                functionList.add(AllCardChannelEnums.JXH.name());
            }
            if ((functions & 0x40000000) != 0x00) {
                functionList.add(AllCardChannelEnums.LXJ.name());
            }
        }
        return functionList;
    }

}
