package cn.caijiajia.customercenter.migration.card.service;

import cn.caijiajia.customercenter.base.constant.CustomerConstant;
import cn.caijiajia.customercenter.card.bo.datamove.ClosedUserCard;
import cn.caijiajia.customercenter.card.bo.datamove.ClosedUserPreBindCard;
import cn.caijiajia.customercenter.card.mapper.CardBackupMapper;
import cn.caijiajia.customercenter.card.po.CardBackup;
import cn.caijiajia.customercenter.card.repository.CardBackupRepo;
import cn.caijiajia.customercenter.migration.card.po.ClosedUserBackupInfo;
import cn.caijiajia.customercenter.migration.card.repository.ClosedUserBackupInfoRepo;
import cn.caijiajia.customercenter.migration.enums.DataOperationEnums;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 卡注销备份信息数据迁移 来源数据：card.closed_user_backup_info
 *
 * @author 黄昊
 * @date 2024/6/25 4:29 PM
 */
@Service
public class ClosedUserBackupInfoDataMoveService implements IDataSynHandle<ClosedUserBackupInfo> {

    private static final String TYPE_CARD = "card";

    private static final String TYPE_PRE_CARD = "pre_card";

    @Resource
    private ClosedUserBackupInfoRepo closedUserBackupInfoRepo;

    @Resource
    private CardBackupMapper cardBackupMapper;

    @Resource
    private CardBackupRepo cardBackupRepo;

    @Override
    public List<ClosedUserBackupInfo> fetchData(Long minId, Long maxId) {
        if (Objects.isNull(minId) || Objects.isNull(maxId) || minId > maxId) {
            return new ArrayList<>();
        }
        return closedUserBackupInfoRepo.findMoveData(minId, maxId);
    }

    @Override
    public List<ClosedUserBackupInfo> fetchDataByPk(IncrementDataSynTask task) {
        ClosedUserBackupInfo closedUserBackupInfo = null;
        if (!DataOperationEnums.DELETE.name().equals(task.getDataOperationType()) && !"CARD_ID".equals(task.getDataPkType())) {
            closedUserBackupInfo = closedUserBackupInfoRepo.findByPrimaryKey(Integer.valueOf(task.getDataPk()));
        }
        return Objects.nonNull(closedUserBackupInfo) ? Lists.newArrayList(closedUserBackupInfo) : new ArrayList<>();
    }

    @Override
    public boolean compareData(ClosedUserBackupInfo data, String pkType, Object pk) {

        String dataPk = String.valueOf(pk);
        if (Objects.isNull(data)) {
            if ("CARD_ID".equals(pkType)) {
                // 证明是删除。对比原表新表都没有即可
                if (!dataPk.endsWith("_card")) {
                    return true;
                }
                String cardId;
                if (dataPk.endsWith("_pre_card")) {
                    cardId = dataPk.replace("_pre_card", "");
                } else {
                    cardId = dataPk.replace("_card", "");
                }
                // 查询表中是否存在，如果存在，则有异常
                CardBackup cardBackup = cardBackupRepo.findByCardId(cardId);
                if (Objects.nonNull(cardBackup)) {
                    throw CompareException.of("原数据已删除，客户中心存在：" + cardId);
                } else {
                    return true;
                }
            }
            throw SkipSynException.of("原数据不存在，跳过比对");
        }

        if (!TYPE_CARD.equals(data.getInfoType()) && !TYPE_PRE_CARD.equals(data.getInfoType())) {
            return true;
        }
        // 根据uid+cardNo 查询表中是否存在，如果存在跳过比对
        if (TYPE_PRE_CARD.equals(data.getInfoType())) {
            CardBackup cardBackup = cardBackupRepo.getCard(data.getUid(), data.getCardNo());
            if (Objects.nonNull(cardBackup)) {
                throw SkipSynException.of("改预绑卡数据已有实名卡备份，跳过比对");
            }
        }

        // 根据cardid+注销事件查询迁移表中数据
        String cardid = data.getCardId();
        List<CardBackup> cardBackups = cardBackupRepo.getCardWithCardId(cardid);
        // 对应条数比对
        numberCompare(cardBackups, "closedUserBackUpInfo:");

        // 字段比对
        CardBackup cardBackup = cardBackups.get(0);
        // uid比对
        compare(data.getUid(), cardBackup.getUid(), "uid不一致");
        // 卡号比对
        compare(data.getCardNo(), cardBackup.getCardNo(), "cardNo不一致");
        if (TYPE_CARD.equals(data.getInfoType())) {
            ClosedUserCard card = JSON.parseObject(data.getBackupInfo(), ClosedUserCard.class);
            // cardBin比对
            compare(card.getCardBin(), cardBackup.getCardBin(), "cardBin不一致");
            // 手机号比对
            compare(card.getMobile(), cardBackup.getMobile(), "mobile不一致");
            // creditCardLimit 比对
            compare(card.getCreditcardLimit(), cardBackup.getCreditCardLimit(), "creditCardLimit不一致");
            // creditCardDueDate比对
            compare(card.getCreditcardDueDate(), cardBackup.getCreditCardDueDate(), "creditCardDueDate不一致");
            // cardType比对
            compare(card.getCardType(), cardBackup.getCardType(), "cardType不一致");
            // 身份证号比对
            compare(data.getCertificateNo(), cardBackup.getCertificateNo(), "certificateNo不一致");

        } else {
            ClosedUserPreBindCard preBindCard = JSON.parseObject(data.getBackupInfo(), ClosedUserPreBindCard.class);
            // cardBin比对
            compare(preBindCard.getCardBin(), cardBackup.getCardBin(), "cardBin不一致");
            // 手机号比对
            compare(preBindCard.getMobile(), cardBackup.getMobile(), "mobile不一致");
            // creditCardLimit 比对
            compare(preBindCard.getCreditcardLimit(), cardBackup.getCreditCardLimit(), "creditCardLimit不一致");
            // creditCardDueDate比对
            compare(preBindCard.getCreditcardDueDate(), cardBackup.getCreditCardDueDate(), "creditCardDueDate不一致");
            // 身份证号比对
            compare(preBindCard.getOwnerId(), cardBackup.getCertificateNo(), "certificateNo不一致");
            // cardType比对
            compare(preBindCard.getCardType(), cardBackup.getCardType(), "cardType不一致");
            // 姓名比对
            compare(preBindCard.getOwnerName(), cardBackup.getName(), "name不一致");
        }
        return true;
    }

    @Override
    public boolean synData(ClosedUserBackupInfo data) throws SkipSynException {
        if (!TYPE_CARD.equals(data.getInfoType()) && !TYPE_PRE_CARD.equals(data.getInfoType())) {
            throw SkipSynException.of("非card或pre_card类型的备份数据，无需迁移");
        }
        CardBackup cardBackup = new CardBackup();
        cardBackup.setUid(data.getUid());
        cardBackup.setCardId(data.getCardId());
        cardBackup.setCardNo(data.getCardNo());
        cardBackup.setClosedAt(data.getClosedAt());
        cardBackup.setCreatedAt(data.getCreatedAt());
        cardBackup.setUpdatedAt(data.getUpdatedAt());
        cardBackup.setCertificateNo(data.getCertificateNo());
        if (TYPE_CARD.equals(data.getInfoType())) {
            ClosedUserCard card = JSON.parseObject(data.getBackupInfo(), ClosedUserCard.class);
            cardBackup.setCardBin(card.getCardBin());
            cardBackup.setMobile(card.getMobile());
            cardBackup.setCreditCardLimit(card.getCreditcardLimit());
            cardBackup.setCreditCardDueDate(card.getCreditcardDueDate());
            if (Objects.nonNull(card.getFunctions()) && card.getFunctions() > 0) {
                List<String> cardBindChannels = CardHistoryDataMoveService.convert(card.getFunctions());
                if (CollectionUtils.isNotEmpty(cardBindChannels)) {
                    cardBackup.setBindChannels(String.join(",", cardBindChannels));
                }
            }
            cardBackup.setCardType(card.getCardType());
        } else {
            ClosedUserPreBindCard preBindCard = JSON.parseObject(data.getBackupInfo(), ClosedUserPreBindCard.class);
            cardBackup.setCardBin(preBindCard.getCardBin());
            cardBackup.setMobile(preBindCard.getMobile());
            cardBackup.setCreditCardLimit(preBindCard.getCreditcardLimit());
            cardBackup.setCreditCardDueDate(preBindCard.getCreditcardDueDate());
            cardBackup.setCertificateNo(preBindCard.getOwnerId());
            cardBackup.setName(preBindCard.getOwnerName());
            cardBackup.setCertificateType(Objects.nonNull(preBindCard.getOwnerIdType()) ? String.valueOf(preBindCard.getOwnerIdType()) : "");
            cardBackup.setCardType(preBindCard.getCardType());
        }

        cardBackupMapper.save(cardBackup);
        return true;
    }

    @Override
    public boolean synIncrementData(ClosedUserBackupInfo data, String operationType) {
        // by cardid查询备份信息是否已存在，如果存在则跳过
        String cardId = data.getCardId();
        CardBackup cardBackup = cardBackupRepo.findByCardId(cardId);
        if (Objects.nonNull(cardBackup)) {
            throw SkipSynException.of("该卡cardid对应备份信息已存在，暂跳过");
        }
        if (cardId.startsWith(CustomerConstant.PRE_SUF)) {
            cardId = cardId.replace(CustomerConstant.PRE_SUF, "");
            CardBackup cardBackupWithPre = cardBackupRepo.findByCardId(cardId);
            // 从card中迁移过来的实名卡也没有客户号，但是对应的CertificateType是空的。如果该数据是cc已写入的预绑卡数据，则CertificateType不是空的
            if (Objects.nonNull(cardBackupWithPre) && StringUtils.isBlank(cardBackupWithPre.getCustomerNo()) && StringUtils.isNotBlank(cardBackupWithPre.getCertificateType())) {
                throw SkipSynException.of("该预绑卡cardid对应备份信息已存在，暂跳过");
            }
        }

        this.synData(data);
        return true;
    }

    @Override
    public boolean deleteData(String dataTable, String dataPkType, String dataPk) throws SkipSynException {

        // 删除对应卡信息
        String[] infos = dataPk.split("_");
        cardBackupRepo.deleteByCardId(infos[0]);

        return true;
    }

    @Override
    public boolean dataRepair(ClosedUserBackupInfo data, String dataPkType, String dataPk, String errMsg) {
        if (Objects.isNull(data)) {
            if ("CARD_ID".equals(dataPkType)) {
                // 证明是删除。对比原表新表都没有即可
                if (!dataPk.endsWith("_card")) {
                    return true;
                }
                String cardId;
                if (dataPk.endsWith("_pre_card")) {
                    cardId = dataPk.replace("_pre_card", "");
                } else {
                    cardId = dataPk.replace("_card", "");
                }
                // 查询表中是否存在，如果存在，则进行删除
                CardBackup cardBackup = cardBackupRepo.findByCardId(cardId);
                if (Objects.nonNull(cardBackup)) {
                    cardBackupRepo.deleteByCardId(cardId);
                    return true;
                } else {
                    return true;
                }
            } else {
                throw SkipSynException.of("原数据不存在，跳过比对");
            }
        }
        // 将客户中心对不平数据删除
        cardBackupRepo.deleteByCardId(data.getCardId());

        // 走增量同步数据重新同步一次
        synIncrementData(data, null);

        // 同步完成，重新对数
        compareData(data, null, null);

        return true;
    }

}
