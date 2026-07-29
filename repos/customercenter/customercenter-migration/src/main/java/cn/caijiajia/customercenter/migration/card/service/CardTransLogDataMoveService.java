package cn.caijiajia.customercenter.migration.card.service;

import cn.caijiajia.card.common.constant.CardTransType;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.datamove.AllCardChannelEnums;
import cn.caijiajia.customercenter.card.po.CardChangeLog;
import cn.caijiajia.customercenter.card.repository.CardChangeLogRepo;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.migration.bo.card.CardBindRecordBo;
import cn.caijiajia.customercenter.migration.card.mapper.CardTransLogMapper;
import cn.caijiajia.customercenter.migration.card.po.CardTransLog;
import cn.caijiajia.customercenter.migration.card.repository.CardTransLogRepo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 卡操作记录数据迁移 card.card_trans_log
 *
 * @author 黄昊
 * @date 2024/6/25 4:03 PM
 */
@Service
@Slf4j
public class CardTransLogDataMoveService implements IDataSynHandle<CardTransLog> {

    private static final String ADD_FUNCTION = "ADD_FUNCTION";

    private static final String REMOVE_FUNCTION = "REMOVE_FUNCTION";

    @Resource
    private CardTransLogRepo cardTransLogRepo;

    @Resource
    private CardChangeLogRepo cardChangeLogRepo;

    @Resource
    private CardService cardService;

    @Resource
    private CardTransLogMapper cardTransLogMapper;

    @Override
    public List<CardTransLog> fetchData(Long minId, Long maxId) {
        if (Objects.isNull(minId) || Objects.isNull(maxId) || minId > maxId) {
            return new ArrayList<>();
        }
        return cardTransLogRepo.findMoveData(minId, maxId);
    }

    @Override
    public List<CardTransLog> fetchDataByPk(IncrementDataSynTask task) {
        CardTransLog cardTransLog = cardTransLogRepo.findByPrimaryKey(Integer.valueOf(task.getDataPk()));
        return Objects.nonNull(cardTransLog) ? Lists.newArrayList(cardTransLog) : new ArrayList<>();
    }

    /**
     * 同步卡交易日志数据到卡变更日志。
     * 该方法将卡交易日志的数据同步到卡变更日志中，主要针对卡的绑定通道进行添加或移除的操作。
     *
     * @param data 卡交易日志对象，包含卡的相关交易信息。
     * @return boolean 总是返回true，表示数据同步操作成功。
     * @throws SkipSynException 如果需要跳过同步操作，则抛出此异常。
     */
    @Override
    public boolean synData(CardTransLog data) throws SkipSynException {
        CardChangeLog cardChangeLog = new CardChangeLog();

        // 设置卡变更日志的基本信息，基于卡交易日志的数据。
        cardChangeLog.setUid(data.getUid());
        cardChangeLog.setCardNo(data.getCardNo());
        cardChangeLog.setCardType(data.getCardType());
        cardChangeLog.setChangeSource(data.getFromAppName());
        // 获取交易类型，并根据特定的操作类型转换为卡变更类型的名称。
        String changeType = data.getTransType();
        if (ADD_FUNCTION.equals(changeType)) {
            changeType = CardChangeTypeEnum.ADD_BIND_CHANNEL.name();
        } else if (REMOVE_FUNCTION.equals(changeType)) {
            changeType = CardChangeTypeEnum.REMOVE_BIND_CHANNEL.name();
        }
        cardChangeLog.setChangeType(changeType);
        cardChangeLog.setChangeChannel(data.getTransDetails());

        // 设置变更时间和创建时间，由于源表没有修改时间，这里使用创建时间作为更新时间。
        cardChangeLog.setCreatedAt(data.getCreatedAt());
        // 源表没有修改时间
        cardChangeLog.setUpdatedAt(data.getCreatedAt());

        // 保存卡变更日志到数据库。
        cardChangeLogRepo.save(cardChangeLog);

        return true;
    }

    @Override
    public boolean compareData(CardTransLog data, String pkType, Object pk) {
        if (Objects.isNull(data)) {
            throw SkipSynException.of("查询原数据为空,跳过比对");
        }
        // 根据操作cardNo+操作类型+时间 查询客户中心表中操作记录数据
        String changeType = data.getTransType();
        List<String> ccChangeType = Lists.newArrayList();
        if (ADD_FUNCTION.equals(changeType)) {
            ccChangeType.add(CardChangeTypeEnum.ADD_BIND_CHANNEL.name());
            ccChangeType.add(CardChangeTypeEnum.CARD_REAL_NAME.name());
        } else if (REMOVE_FUNCTION.equals(changeType)) {
            ccChangeType.add(CardChangeTypeEnum.REMOVE_BIND_CHANNEL.name());
        }else {
            ccChangeType.add(changeType);
        }

        List<String> changeChannels = Lists.newArrayList();
        if (StringUtils.isNotBlank(data.getTransDetails())) {
            changeChannels.add(data.getTransDetails());
            if (AllCardChannelEnums.BALANCE_TRANSFER.name().equals(data.getTransDetails())) {
                changeChannels.add(AllCardChannelEnums.HB.name());
            }
        }
        List<CardChangeLog> cardChangeLogs = cardChangeLogRepo.getCardChangeLogs(data.getUid(), data.getCardNo(), data.getCreatedAt(), ccChangeType, changeChannels);
        // 对应条数比对（原card系统会存在同一时间落入多条情况，定制化比对条数）
        this.numberCompare(cardChangeLogs, data);

        // 字段比对
        filedCompare(data, cardChangeLogs);

        // 接口逻辑比对
        apiRespCompare(data.getUid());

        return true;
    }

    /**
     * 数据条数比对
     *
     * @param cardChangeLogs cc中卡变更记录
     * @param data           本次比对的卡数据
     */
    private void numberCompare(List<CardChangeLog> cardChangeLogs, CardTransLog data) {
        // 查询原操作记录表同一时间有多少条
        List<CardTransLog> cardTransLogs = cardTransLogRepo.getCardTransLogs(data.getUid(), data.getCardNo(), data.getCreatedAt(), data.getTransType(), data.getTransDetails());
        if (cardChangeLogs.size() != cardTransLogs.size()) {
            throw CompareException.of("数据比对失败，卡交易记录数据条数不一致，card记录条数：" + cardTransLogs.size() + "，cc记录条数：" + cardChangeLogs.size());
        }

    }

    /**
     * 查询接口逻辑返回数据比对
     *
     * @param uid 查询用户uid
     */
    private void apiRespCompare(String uid) {

        // card系统查询变更记录
        List<CardBindRecordBo> cardBindRecordBoList = cardTransLogMapper.selectCardBindRecordsByUid(uid);

        // 查询客户中心用户的变更记录
        List<String> changeTypes = Lists.newArrayList(CardChangeTypeEnum.ADD_BIND_CHANNEL.name(), CardChangeTypeEnum.REMOVE_BIND_CHANNEL.name(), CardChangeTypeEnum.BIND.name(),CardChangeTypeEnum.CARD_REAL_NAME.name());
        List<CardChangeLog> cardChangeLogs = cardChangeLogRepo.getChangeLogByUidAndTypes(uid, changeTypes);
        List<CardBindRecordBo> ccCardBindRecordBoList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(cardChangeLogs)) {
            cardChangeLogs.forEach(cardChangeLog -> ccCardBindRecordBoList.add(convertCardBindRecordBo(cardChangeLog)));
        }

        // 数据比对-数量比对
        if (cardBindRecordBoList.size() != ccCardBindRecordBoList.size()) {
            throw CompareException.of("cardTransLog:逻辑比对，数量不一致，card:" + cardBindRecordBoList.size() + ",cc:" + ccCardBindRecordBoList.size());
        }
        // 数据比对-字段比对
        List<CardBindRecordBo> diff = cardBindRecordBoList.stream()
                .filter(cardBindRecord -> ccCardBindRecordBoList.stream().noneMatch(ccCardBindRecord -> same(cardBindRecord, ccCardBindRecord)))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(diff)) {
            throw CompareException.of("cardTransLog:逻辑比对，数据不一致，diff:" + uid);
        }
    }

    /**
     * card中返回操作记录对象与客户中心中操作记录对象是否一致
     *
     * @param cardItem card中操作记录
     * @param ccItem   客户中心中操作记录
     * @return 是否一致
     */
    private boolean same(CardBindRecordBo cardItem, CardBindRecordBo ccItem) {
        String ccTransDetails = "HB".equals(ccItem.getTransDetails()) ? AllCardChannelEnums.BALANCE_TRANSFER.name() : ccItem.getTransDetails();
        if (CardTransType.BIND.equals(cardItem.getTransType())) {
            return cardItem.getCardNo().equals(ccItem.getCardNo())
                    && cardItem.getTransType().equals(ccItem.getTransType())
                    && cardItem.getCreatedAt().equals(ccItem.getCreatedAt());
        } else {
            return cardItem.getCardNo().equals(ccItem.getCardNo())
                    && cardItem.getTransType().equals(ccItem.getTransType())
                    && cardItem.getTransDetails().equals(ccTransDetails)
                    && cardItem.getCreatedAt().equals(ccItem.getCreatedAt());
        }
    }

    /**
     * 转换为card查询变更记录bo
     *
     * @param cardChangeLog 卡变更记录
     * @return 原card系统变更记录
     */
    private CardBindRecordBo convertCardBindRecordBo(CardChangeLog cardChangeLog) {

        String transDetails = AllCardChannelEnums.HB.name().equals(cardChangeLog.getChangeChannel()) ? AllCardChannelEnums.BALANCE_TRANSFER.name() :
                cardChangeLog.getChangeChannel();
        CardTransType cardTransType = convertTransType(cardChangeLog.getChangeType());
        return CardBindRecordBo.builder()
                .cardNo(cardChangeLog.getCardNo())
                .createdAt(cardChangeLog.getCreatedAt())
                .transDetails(transDetails)
                .transType(cardTransType)
                .uid(cardChangeLog.getUid())
                .build();
    }

    /**
     * 转换卡操作类型
     *
     * @param changeType 变更类型
     * @return card返回的卡操作类型
     */
    private CardTransType convertTransType(String changeType) {
        if (CardChangeTypeEnum.ADD_BIND_CHANNEL.name().equals(changeType)) {
            return CardTransType.ADD_FUNCTION;
        }
        if (CardChangeTypeEnum.REMOVE_BIND_CHANNEL.name().equals(changeType)) {
            return CardTransType.REMOVE_FUNCTION;
        }
        return CardTransType.valueOf(changeType);
    }

    /**
     * 字段比对
     *
     * @param data           card数据
     * @param cardChangeLogs 客户中心数据
     */
    private void filedCompare(CardTransLog data, List<CardChangeLog> cardChangeLogs) {
        CardChangeLog cardChangeLog = cardChangeLogs.get(0);
        // 字段比对
        // uid比对
        compare(data.getUid(), cardChangeLog.getUid(), "字段比对-uid不一致");
        // cardType比对
        compare(data.getCardType(), cardChangeLog.getCardType(), "字段比对-cardType不一致");
        // 操作渠道比对
        String changeChannel = cardChangeLog.getChangeChannel();
        if (StringUtils.isNotBlank(changeChannel) && AllCardChannelEnums.HB.name().equals(changeChannel)) {
            changeChannel = AllCardChannelEnums.BALANCE_TRANSFER.name();
        }
        compare(data.getTransDetails(), changeChannel, "字段比对-操作渠道不一致");
        // 渠道比对
//        compare(data.getFromAppName(), cardChangeLog.getChangeSource(), "字段比对-操作数据来源不一致");
    }

    @Override
    public boolean synIncrementData(CardTransLog data, String operationType) {
        this.synData(data);
        return true;
    }

    @Override
    public boolean dataRepair(CardTransLog data, String dataPkType, String dataPk, String errMsg) {
        // 对不上的数据大致思路是将客户中心中已存在的操作记录先删除，再重新插入

        // 重新对一遍数，避免因为同一uid数据，前一次修复了，后一次操作执行重复
        boolean pass = false;
        try {
            pass = compareData(data, dataPkType, dataPk);
        } catch (Exception e) {
            log.info("card_trans_log修复对比前不通过:{}", JSON.toJSONString(data));
        }
        if (pass) {
            return true;
        }

        // 删除客户中心中存储不正确的操作记录数据
        cardChangeLogRepo.deleteCardChangeLog(data.getUid());

        // 查询该uid下的原card表变更记录
        List<CardTransLog> cardTransLogs = cardTransLogRepo.getCardTransLogsWithUid(data.getUid());
        if (CollectionUtils.isEmpty(cardTransLogs)) {
            return true;
        }

        // 数据插入
        cardTransLogs.forEach(this::synData);

        // 再次执行对数逻辑
        compareData(data, dataPkType, dataPk);

        return true;
    }


}
