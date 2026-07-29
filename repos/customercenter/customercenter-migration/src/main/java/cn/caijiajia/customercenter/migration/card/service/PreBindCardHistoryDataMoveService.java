package cn.caijiajia.customercenter.migration.card.service;

import cn.caijiajia.card.common.constant.CardType;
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
import cn.caijiajia.customercenter.migration.card.po.OriginalCard;
import cn.caijiajia.customercenter.migration.card.po.OriginalCardBin;
import cn.caijiajia.customercenter.migration.card.po.PreBindCard;
import cn.caijiajia.customercenter.migration.card.repository.OriginalCardBinRepo;
import cn.caijiajia.customercenter.migration.card.repository.OriginalCardRepo;
import cn.caijiajia.customercenter.migration.card.repository.PreBindCardRepo;
import cn.caijiajia.customercenter.migration.enums.DataOperationEnums;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.po.UserDel;
import cn.caijiajia.customercenter.migration.personas.repository.UserDelRepo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.util.ObjectCompareUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 预绑卡数据迁移 来源数据表：card.pre_bind_card
 *
 * @author 黄昊
 * @date 2024/6/25 11:04 AM
 */
@Slf4j
@Service
public class PreBindCardHistoryDataMoveService implements IDataSynHandle<PreBindCard> {

    @Resource
    private PreBindCardRepo preBindCardRepo;

    @Resource
    private CardRepo cardRepo;

    @Resource
    private CardChannelRepo cardChannelRepo;

    @Resource
    private UserDelRepo userDelRepo;

    @Resource
    private CardBackupRepo cardBackupRepo;

    @Resource
    private OriginalCardBinRepo originalCardBinRepo;

    @Resource
    private OriginalCardRepo originalCardRepo;

    @Resource
    private CardService cardService;

    @Resource
    private CardHistoryDataMoveService cardHistoryDataMoveService;

    @Resource
    private PreBindCardHistoryDataMoveService proxy;

    @Resource
    private DistributedLock distributedLock;

    @Override
    public List<PreBindCard> fetchData(Long minId, Long maxId) {
        if (Objects.isNull(minId) || Objects.isNull(maxId) || minId > maxId) {
            return new ArrayList<>();
        }
        // 查询preBindCard原表数据
        return preBindCardRepo.findMoveData(minId, maxId);
    }


    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = SkipSynException.class, propagation = Propagation.REQUIRES_NEW)
    public boolean synData(PreBindCard data) throws SkipSynException {

        // 查询该卡在卡表中是否已存在，如已经存在代表该卡已实名，不用再迁移到卡表中
        Card card = cardRepo.getCardByCardNo(data.getCardNo(), data.getUid());
        log.info("当前迁移预绑卡数据:{},查询card是否存在结果:{}", JSON.toJSONString(data), JSON.toJSONString(data));
        if (Objects.nonNull(card)) {
            throw SkipSynException.of("该卡已存在，无需迁移");
        }
        // 数据迁移处理
        // 查询用户是否已删除（注销），如果注销了则直接迁移到备份表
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

    @Override
    public List<PreBindCard> fetchDataByPk(IncrementDataSynTask task) {
        // 查询对应的源数据
        PreBindCard preBindCard = null;
        if (!DataOperationEnums.DELETE.name().equals(task.getDataOperationType()) && !"CARD_ID".equals(task.getDataPkType())) {
            preBindCard = preBindCardRepo.findByPrimaryKey(Integer.valueOf(task.getDataPk()));
        }
        return Objects.nonNull(preBindCard) ? Lists.newArrayList(preBindCard) : new ArrayList<>();
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = SkipSynException.class, propagation = Propagation.REQUIRES_NEW)
    @Override
    public boolean synIncrementData(PreBindCard data, String operationType) {

        // 如果是插入或者更新，则查询新客户中心中该卡是否已存在，不存在则新增，存在则修改
        distributedLock.lock(CardService.CARD_OPERATE_KEY + data.getUid() + data.getCardNo());
        try {
            Card card = cardRepo.getCardByCardNo(data.getCardNo(), data.getUid());
            if (Objects.isNull(card)) {
                // 插入
                this.synData(data);
            } else {
                // 如果卡已存在且实名,，则跳过处理（因为card表会处理）,owner数据为true,代表该数据是从card进来的，预绑卡不应修改
                if (StringUtils.isNotBlank(card.getCustomerNo()) || BooleanUtils.isTrue(card.getOwner())) {
                    log.info("该卡已实名，跳过该条预绑卡binlog处理:{}", JSON.toJSONString(data));
                    return true;
                }
                // 如果预绑卡数据已存在，则修改
                updateCardData(data, card);

                // 修改渠道信息
                updateCardChannel(data);
            }
            return true;
        } finally {
            distributedLock.unlock(CardService.CARD_OPERATE_KEY + data.getUid() + data.getCardNo());
        }
    }

    @Override
    public boolean deleteData(String dataTable, String dataPkType, String dataPk) throws SkipSynException {

        String cardId = dataPk.replace("PRE-", "");
        // 删除对应卡信息
        cardRepo.deleteByCardId(cardId);

        // 删除绑定关系
        cardChannelRepo.deleteByCardId(cardId);

        return true;
    }

    @Override
    public boolean dataRepair(PreBindCard data, String dataPkType, String dataPk, String errMsg) {

        if (dataNullCompare(data, dataPkType, dataPk)) {
            return true;
        }

        // 根据uid+cardNo 查询客户信息卡表信息
        List<Card> cards = cardRepo.getCardsByCardNo(data.getCardNo(), data.getUid());
        if (CollectionUtils.isEmpty(cards)) {
            throw RepairException.of("preBindCard:未查询到客户中心卡表信息，需排查");
        }

        // 查询当前卡在老的card表是否存在，如果存在，证明该卡已实名，应当删除当前数据，插入card实名数据
        OriginalCard originalCard = originalCardRepo.findCard(data.getCardNo(), data.getUid());

        Card card = cards.get(0);
        if (StringUtils.isNotBlank(card.getCustomerNo())) {
            // 做实名比对逻辑
            boolean compareSuccess = false;
            try {
                compareSuccess = cardHistoryDataMoveService.compareData(originalCard, null, null);
            } catch (Exception e) {
                log.warn("pre_bind_card 实名重比对失败", e);
            }
            if (compareSuccess) {
                return true;
            }
        }
        if (errMsg.contains("preBindCard.cardChannel:数量不一致") || errMsg.contains("card.cardChannel:HB目标表存在多条")) {
            // 需要删除渠道信息再重新同步渠道信息
            String cardId = String.valueOf(data.getCardId()).replace("PRE-", "");
            cardChannelRepo.deleteByCardId(cardId);
        }
        if (Objects.nonNull(originalCard)) {
            // 重新做数据同步逻辑
            boolean insertSuccess = cardHistoryDataMoveService.synIncrementData(originalCard, null);
            if (!insertSuccess) {
                throw RepairException.of("preBindCard:数据修复失败-实名卡重新做数据同步逻辑失败");
            }

            // 插入成功后进行数据比对，比对通过才算修复成功
            boolean compareSuccess = cardHistoryDataMoveService.compareData(originalCard, null, null);
            if (!compareSuccess) {
                throw RepairException.of("preBindCard:数据修复失败-实名卡数据对比失败");
            }
        } else {
            // 证明当前卡未实名，可走增量同步逻辑，重新进行同步
            boolean repairSuccess = proxy.synIncrementData(data, null);
            if (!repairSuccess) {
                throw RepairException.of("preBindCard:数据修复失败-预绑卡重新做数据同步逻辑失败");
            }
            // 重新进行数据比对
            boolean compareSuccess = compareData(data, null, null);
            if (!compareSuccess) {
                throw RepairException.of("preBindCard:数据修复失败-预绑卡数据对比失败");
            }
        }
        return true;
    }

    @Override
    public boolean compareData(PreBindCard data, String pkType, Object pk) {

        if (dataNullCompare(data, pkType, pk)) {
            return true;
        }

        // 根据uid+cardNo 查询卡信息
        List<Card> cards = cardRepo.getCardsByCardNo(data.getCardNo(), data.getUid());

        // 判断当前用户是否是已注销用户
        UserDel userDeal = userDelRepo.getUserDel(data.getUid());
        if (Objects.nonNull(userDeal) && CollectionUtils.isNotEmpty(cards)) {
            throw CompareException.of("preBindCard:用户已注销，卡数据应入备份表");
        }

        // 数量比对
        numberCompare(cards, "preBindCard:");

        Card card = cards.get(0);
        if (BooleanUtils.isTrue(card.getOwner()) || StringUtils.isNotBlank(card.getCustomerNo())) {
            // 如果owner是true或者客户不为空,代表该cardNo数据是从客户中心来的，在card中进行比对，不在预绑卡比对
            return true;
        }
        // 表中逐字段比对
        filedCompare(data, card);

        // 代码逻辑比对
        apiRespCompare(data);

        return true;
    }

    private boolean dataNullCompare(PreBindCard data, String pkType, Object pk) {
        if (Objects.isNull(data)) {
            if ("CARD_ID".equals(pkType) && Objects.nonNull(pk)) {
                // 证明是删除。对比原表新表都没有即可
                String cardId = String.valueOf(pk).replace("PRE-", "");
                // 查询表中是否存在，如果存在，则有异常
                Card card = cardRepo.getCardByCardId(cardId);
                if (Objects.nonNull(card)) {
                    if (StringUtils.isBlank(card.getCustomerNo())) {
                        // 查询原card表是否存在，如果不存在则删除
                        OriginalCard originalCard = originalCardRepo.findCard(card.getCardNo(), card.getUid());
                        if(Objects.isNull(originalCard)){
                            cardRepo.deleteByCardid(cardId);
                            return true;
                        }else {
                            throw CompareException.of("原数据已删除，客户中心存在：" + cardId);
                        }
                    } else {
                        // 数据删除
                        cardRepo.deleteByCardid(cardId);
                        return true;
                    }
                } else {
                    return true;
                }
            }
            throw SkipSynException.of("原数据不存在，跳过比对");
        }
        return false;
    }

    /**
     * 业务代码逻辑对数
     *
     * @param data 原预绑卡信息
     */
    private void apiRespCompare(PreBindCard data) {
        // 查询card中的cardBin
        OriginalCardBin originalCardBin = originalCardBinRepo.getCardBin(data.getCardBin(), data.getCardNo().length());
        CardVo originalCardVo = convertCardVo(data, originalCardBin);

        // 查询客户中心中的预绑卡（走到里的卡是未实名的卡-即预绑卡）
        String cardId = data.getCardId().replace("PRE-", "");
        CardWrapperResp cardWrapperResp = cardService.getCardByCardId(cardId);
        CardVo ccCardVo = ccPreCardRespConertCardVo(cardWrapperResp);

        // 逐字段比对
        Set<String> excludeFields = Sets.newHashSet("functions", "fundttBankCode", "bindStatus", "fromAppName", "createdAt","updatedAt");
        String result = ObjectCompareUtil.fieldsEquals(originalCardVo, ccCardVo, excludeFields);
        if (StringUtils.isNotBlank(result)) {
            log.info("业务比对不通过，origin:：{},cc:{}", JSON.toJSONString(originalCardVo), JSON.toJSONString(ccCardVo));
            throw CompareException.of("业务逻辑返回结果比对不通过：" + result);
        }
    }

    /**
     * 将客户中心预绑卡转成cardvo
     *
     * @param cardWrapperResp 客户中心预绑卡查询返回信息
     * @return cardvo
     */
    private CardVo ccPreCardRespConertCardVo(CardWrapperResp cardWrapperResp) {
        if (Objects.isNull(cardWrapperResp)) {
            return null;
        }
        cn.caijiajia.customercenter.base.vo.CardVo ccCardVo = cardWrapperResp.getCardVo();
        CardVo cardVo = new CardVo();
        cardVo.setBankName(ccCardVo.getBankName());
        cardVo.setCardBin(ccCardVo.getCardBin());
        cardVo.setCardId("PRE-" + ccCardVo.getCardId());
        cardVo.setCardName(ccCardVo.getCardName());
        cardVo.setCardNo(ccCardVo.getCardNo());
        cardVo.setCardType(CardType.valueOf(ccCardVo.getCardType()));
        cardVo.setCertificateNo(ccCardVo.getCertificateNo());
        cardVo.setCertificateType(ccCardVo.getCertificateType());
        cardVo.setCreditLimit(ccCardVo.getCreditCardLimit());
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
        //cardVo.setBindStatus(data.getBindStatus());
        //cardVo.setFundttBankCode(originalCardBin.getFundttBankCode());
        return cardVo;
    }

    /**
     * 转换card查询返回对象
     *
     * @param data            原card中预绑卡对象
     * @param originalCardBin 原card中的cardBin
     * @return cardVo
     */
    private CardVo convertCardVo(PreBindCard data, OriginalCardBin originalCardBin) {

        CardVo cardVo = new CardVo();
        cardVo.setBankName(originalCardBin.getBankName());
        cardVo.setCardBin(data.getCardBin());
        cardVo.setCardId(data.getCardId());
        cardVo.setCardName(originalCardBin.getCardName());
        cardVo.setCardNo(data.getCardNo());
        cardVo.setCardType(CardType.valueOf(data.getCardType()));
        cardVo.setCertificateNo(data.getOwnerId());
        cardVo.setCertificateType(data.getOwnerIdType());
        cardVo.setCreditLimit(data.getCreditcardLimit());
//        cardVo.setBindStatus(data.getBindStatus());
        cardVo.setFundttBankCode(originalCardBin.getFundttBankCode());
        cardVo.setLength(originalCardBin.getLength());
        cardVo.setMobile(data.getMobile());
        cardVo.setRepaymentDay(data.getCreditcardDueDate());
        cardVo.setUid(data.getUid());
        cardVo.setUname(data.getOwnerName());
        cardVo.setUnipayBankCode(originalCardBin.getUnipayBankCode());
        cardVo.setSupernetBankCode(originalCardBin.getSupernetBankCode());
        cardVo.setSupernetBankNo(originalCardBin.getSupernetBankNo());
        cardVo.setBaofuBankCode(originalCardBin.getBaofuBankCode());
        cardVo.setCreatedAt(data.getCreatedAt());
        cardVo.setUpdatedAt(data.getUpdatedAt());
        cardVo.setFromAppName(data.getFromAppName());

        return cardVo;
    }

    private void filedCompare(PreBindCard data, Card card) {

        // cardId比对
        String cardId = data.getCardId().replace("PRE-", "");
        compare(cardId, card.getCardId(), "cardId不一致");
        // cardBin比对
        compare(data.getCardBin(), card.getCardBin(), "cardBin不一致");
        // 手机号比对
        compare(data.getMobile(), card.getMobile(), "mobile不一致");
        // creditCardLimit 比对
        compare(data.getCreditcardLimit(), card.getCreditCardLimit(), "creditCardLimit不一致");
        // creditCardDueDate比对
        compare(data.getCreditcardDueDate(), card.getCreditCardDueDate(), "creditCardDueDate不一致");
        // cardType比对
        compare(data.getCardType(), card.getCardType(), "cardType不一致");
        // 身份证号比对
        compare(data.getOwnerId(), card.getCertificateNo(), "certificateNo不一致");
        // 姓名比对
        compare(data.getOwnerName(), card.getName(), "name不一致");
        // dataSource比对
//        compare(data.getFromAppName(), card.getDataSource(), "dataSource不一致");

        // 绑定渠道比对
        // 根据cardid获取当前客户中心有迁移多少个绑定渠道
        List<CardChannel> ccCardChannels = cardChannelRepo.getCardChannels(cardId);
        List<String> cardBindChannels = covertPreBindChannels(data);
        if (ccCardChannels.size() != cardBindChannels.size()) {
            log.info("preBindCard.cardChannel:数量不一致,card:{},cc:{}", JSON.toJSONString(cardBindChannels), JSON.toJSONString(ccCardChannels));
            throw CompareException.of("preBindCard.cardChannel:数量不一致，card:" + cardBindChannels.size() + "cc:" + ccCardChannels.size());
        }

        if (CollectionUtils.isEmpty(cardBindChannels)) {
            return;
        }
        cardBindChannels.forEach(channel -> {
            // 根据cardId和channel查询渠道信息
            List<CardChannel> cardChannels = cardChannelRepo.getCardChannelsByCardId(cardId, channel);
            // 数量比对
            numberCompare(cardChannels, "preBindCard.cardChannel:");
        });
    }

    /**
     * 修改渠道信息
     *
     * @param data 预绑卡源数据
     */
    private void updateCardChannel(PreBindCard data) {

        // 源预绑卡的渠道信息
        List<String> cardBindChannels = covertPreBindChannels(data);

        // 客户中心中存储的该卡的绑定渠道信息
        String cardId = data.getCardId().replace("PRE-", "");
        List<CardChannel> cardChannels = cardChannelRepo.getCardChannelsWithAllStatus(cardId);

        // 用源表中数据来校准客户中心中渠道表数据
        if (CollectionUtils.isNotEmpty(cardChannels)) {
            // 如果客户中心已存的渠道信息，在预绑渠道信息中不存在，那么需要修改为失效
            List<CardChannel> unEffectiveChannels = cardChannels.stream().filter(cardChannel -> !cardBindChannels.contains(cardChannel.getBindChannel())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(unEffectiveChannels)) {
                unEffectiveChannels.forEach(cardChannel -> {
                    cardChannel.setValid(false);
                    cardChannel.setUpdatedAt(data.getUpdatedAt());
                    cardChannelRepo.updateByPrimaryKey(cardChannel);
                });
            }
            // 如果客户中心已经存在，但是是失效的，在预绑卡中存在，则需要修改为生效
            List<CardChannel> needResetStatusChannels = cardChannels.stream().filter(cardChannel -> cardBindChannels.contains(cardChannel.getBindChannel()) && BooleanUtils.isFalse(cardChannel.getValid())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(needResetStatusChannels)) {
                needResetStatusChannels.forEach(cardChannel -> {
                    cardChannel.setValid(true);
                    cardChannel.setUpdatedAt(data.getUpdatedAt());
                    cardChannelRepo.updateByPrimaryKey(cardChannel);
                });
            }
        }

        if (CollectionUtils.isNotEmpty(cardBindChannels)) {
            // 在源表中有，在客户中心没有，需要插入绑定关系
            List<String> channels = CollectionUtils.isNotEmpty(cardChannels) ? cardChannels.stream().map(CardChannel::getBindChannel).collect(Collectors.toList()) : new ArrayList<>();
            List<String> needInsertChannels = cardBindChannels.stream().filter(c -> !channels.contains(c)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(needInsertChannels)) {
                needInsertChannels.forEach(c -> {
                    CardChannel cardChannel = new CardChannel();
                    cardChannel.setCardId(cardId);
                    cardChannel.setUid(data.getUid());
                    cardChannel.setBindChannel(c);
                    // 迁移过来的数据都为true
                    cardChannel.setValid(true);
                    cardChannel.setCreatedAt(data.getCreatedAt());
                    cardChannel.setUpdatedAt(data.getUpdatedAt());
                    cardChannelRepo.save(cardChannel);
                });
            }
        }


    }

    /**
     * 更新卡信息
     *
     * @param originalCard card系统中的数据
     * @param card         已迁移过来的客户中心中的卡
     */
    private void updateCardData(PreBindCard originalCard, Card card) {
        card.setMobile(originalCard.getMobile());
        card.setCertificateNo(originalCard.getOwnerId());
        card.setName(originalCard.getOwnerName());
        card.setCreditCardLimit(originalCard.getCreditcardLimit());
        card.setCreditCardDueDate(originalCard.getCreditcardDueDate());
        card.setDataSource(originalCard.getFromAppName());
        card.setUpdatedAt(originalCard.getUpdatedAt());
        card.setUpdatedAt(originalCard.getCreatedAt());
        cardRepo.updateByPrimaryKey(card);
    }


    /**
     * 删除用户保存卡信息进入备份表
     *
     * @param data     源预绑卡数据
     * @param userDeal 用户删除记录数据
     */
    private void saveClosedUserBackupData(PreBindCard data, UserDel userDeal) {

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
        cardBackup.setBindChannels(data.getFunction());
        cardBackup.setMobile(data.getMobile());
        cardBackup.setCardBin(data.getCardBin());
        cardBackup.setClosedAt(userDeal.getCreatedAt());
        cardBackup.setCreditCardLimit(data.getCreditcardLimit());
        cardBackup.setCreditCardDueDate(data.getCreditcardDueDate());
        cardBackup.setCertificateType(Objects.nonNull(data.getOwnerIdType()) ? String.valueOf(data.getOwnerIdType()) : "1");
        cardBackup.setCertificateNo(data.getOwnerId());
        cardBackup.setName(data.getOwnerName());
        cardBackup.setDataSource(data.getFromAppName());
        cardBackup.setCreatedAt(new Date());
        cardBackup.setUpdatedAt(new Date());
        cardBackupRepo.save(cardBackup);
    }

    /**
     * 保存卡绑定渠道信息
     *
     * @param data 源card
     */
    private void saveCardChannelData(PreBindCard data) {

        List<String> cardBindChannels = Lists.newArrayList();
        if (StringUtils.isBlank(data.getFunction())) {
            return;
        } else {
            List<String> originalChannel = Arrays.stream(data.getFunction().split(",")).collect(Collectors.toList());
            originalChannel.forEach(channel -> cardBindChannels.add(AllCardChannelEnums.BALANCE_TRANSFER.name().equals(channel) ? AllCardChannelEnums.HB.name() : channel));
        }
        if (CollectionUtils.isEmpty(cardBindChannels)) {
            return;
        }
        String cardId = data.getCardId().replace("PRE-", "");
        cardBindChannels.forEach(cardBindChannel -> {
            CardChannel cardChannel = new CardChannel();
            cardChannel.setCardId(cardId);
            cardChannel.setUid(data.getUid());
            cardChannel.setBindChannel(cardBindChannel);
            // 迁移过来的数据都为true
            cardChannel.setValid(true);
            cardChannel.setCreatedAt(data.getCreatedAt());
            cardChannel.setUpdatedAt(data.getUpdatedAt());
            cardChannelRepo.save(cardChannel);
        });
    }

    /**
     * 预绑卡绑定的渠道列表
     *
     * @param data 源预绑卡数据
     * @return 预绑卡绑定的渠道列表
     */
    private List<String> covertPreBindChannels(PreBindCard data) {
        List<String> cardBindChannels = Lists.newArrayList();
        if (StringUtils.isBlank(data.getFunction())) {
            if (BooleanUtils.isTrue(data.getBindStatus())) {
                cardBindChannels.add(AllCardChannelEnums.HB.name());
            }
        } else {
            List<String> originalChannel = Arrays.stream(data.getFunction().split(",")).collect(Collectors.toList());
            originalChannel.forEach(channel -> cardBindChannels.add(AllCardChannelEnums.BALANCE_TRANSFER.name().equals(channel) ? AllCardChannelEnums.HB.name() : channel));
        }
        return cardBindChannels;
    }

    /**
     * 保存卡信息
     *
     * @param data 需要迁移的预绑卡的卡
     */
    private void saveCardData(PreBindCard data) {
        Card card = new Card();
        card.setUid(data.getUid());
        String cardId = data.getCardId().replace("PRE-", "");
        card.setCardId(cardId);
        card.setCardNo(data.getCardNo());
        card.setCardType(data.getCardType());
        card.setMobile(data.getMobile());
        card.setCardBin(data.getCardBin());
        card.setCreditCardLimit(data.getCreditcardLimit());
        card.setCreditCardDueDate(data.getCreditcardDueDate());
        card.setDataSource(data.getFromAppName());
        card.setCreatedAt(data.getCreatedAt());
        card.setUpdatedAt(data.getUpdatedAt());
        card.setName(data.getOwnerName());
        card.setCertificateNo(data.getOwnerId());
        card.setCertificateType(Objects.nonNull(data.getOwnerIdType()) ? String.valueOf(data.getOwnerIdType()) : "1");
        cardRepo.save(card);
    }
}
