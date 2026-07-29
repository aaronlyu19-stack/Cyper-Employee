package cn.caijiajia.customercenter.migration.job.datarepair;

import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.migration.card.po.OriginalCard;
import cn.caijiajia.customercenter.migration.card.po.PreBindCard;
import cn.caijiajia.customercenter.migration.card.repository.OriginalCardRepo;
import cn.caijiajia.customercenter.migration.card.repository.PreBindCardRepo;
import cn.caijiajia.customercenter.migration.enums.ExecuteStatusEnum;
import cn.caijiajia.customercenter.migration.po.HistoryDataSynTask;
import cn.caijiajia.customercenter.migration.registory.HistoryDataSynTaskRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * fromappname字段不一致修复
 *
 * @author 黄昊
 * @date 2024/11/1 4:34 PM
 */
@Service
@Slf4j
public class CardFromAppNameFixService {

    private static final String FROM_APP_NAME_FIX = "FROM_APP_NAME_FIX";

    private static final String FROM_APP_NAME_FIX_DESC = "fromappname字段不一致修复";

    private static final String FROM_APP_NAME_FIX_TABLE = "customercenter.card";

    @Resource
    private HistoryDataSynTaskRepo historyDataSynTaskRepo;

    @Resource
    private CardRepo cardRepo;

    @Resource
    private OriginalCardRepo originalCardRepo;

    @Resource
    private PreBindCardRepo preBindCardRepo;


    /**
     * card表fromappname字段不一致修复
     *
     * @param dataNumber 每次处理数据量
     */
    public void cardFromAppNameFix(Integer dataNumber, Long fixMaxId, List<Long> idList) {

        List<Card> cardList;
        if (CollectionUtils.isNotEmpty(idList)) {
            cardList = cardRepo.getCardByIds(idList);

            // fromAppName对比修复
            for (Card card : cardList) {
                try {
                    fromAppNameFixHandle(card);
                } catch (Exception e) {
                    log.error("fromAppName对比修复异常：{}", JSON.toJSONString(card), e);
                }
            }
            return;
        }

        Long maxId = historyDataSynTaskRepo.queryMaxIdByDataType(FROM_APP_NAME_FIX);
        // 第一次进来时候设置最小id
        if (maxId == null) {
            maxId = 90550363L;
        }
        // 保存处理任务
        HistoryDataSynTask synTask = new HistoryDataSynTask();
        synTask.setDataType(FROM_APP_NAME_FIX);
        synTask.setDataTypeDecs(FROM_APP_NAME_FIX_DESC);
        synTask.setDataTable(FROM_APP_NAME_FIX_TABLE);
        synTask.setExecuteStatus(ExecuteStatusEnum.PROCESSING.name());
        Long minId = maxId + 1;
        synTask.setMinId(minId);
        maxId = maxId + dataNumber;
        if (Objects.nonNull(fixMaxId) && maxId > fixMaxId) {
            maxId = fixMaxId;
        }
        synTask.setMaxId(maxId);
        if (minId >= maxId) {
            return;
        }
        synTask.setTaskCode(UUID.randomUUID().toString());
        historyDataSynTaskRepo.save(synTask);

        // 查询需要处理的数据
        cardList = cardRepo.getCardBetweenId(minId, maxId);
        if (CollectionUtils.isEmpty(cardList)) {
            synTask.setExecuteStatus(ExecuteStatusEnum.SUCCESS.name());
            historyDataSynTaskRepo.updateByPrimaryKey(synTask);
            return;
        }

        // fromAppName对比修复
        for (Card card : cardList) {
            try {
                fromAppNameFixHandle(card);
            } catch (Exception e) {
                log.error("fromAppName对比修复异常：{}", JSON.toJSONString(card), e);
            }
        }

        // 更新状态为成功
        synTask.setExecuteStatus(ExecuteStatusEnum.SUCCESS.name());
        historyDataSynTaskRepo.updateByPrimaryKey(synTask);
    }

    /**
     * fromAppNameFix 处理
     *
     * @param card 查询出可能需要处理的卡
     */
    private void fromAppNameFixHandle(Card card) {
        // 查询老card数据 (customerNo为空则为预绑卡)
        if (StringUtils.isNotBlank(card.getCustomerNo())) {
            OriginalCard originalCard = originalCardRepo.findCard(card.getCardId());
            if (Objects.nonNull(originalCard) && !card.getDataSource().equals(originalCard.getFromAppName())) {
                if (StringUtils.isBlank(originalCard.getFromAppName())) {
                    card.setDataSource(null);
                } else {
                    card.setDataSource(originalCard.getFromAppName());
                }
                cardRepo.updateByPrimaryKeyHints(card, new Hints<Card>().ignoreNullValue(false));
            }
        } else {
            PreBindCard preBindCard = preBindCardRepo.findCard("PRE-" + card.getCardId());
            if (Objects.nonNull(preBindCard) && !card.getDataSource().equals(preBindCard.getFromAppName())) {
                if (StringUtils.isBlank(preBindCard.getFromAppName())) {
                    card.setDataSource(null);
                } else {
                    card.setDataSource(preBindCard.getFromAppName());
                }
                cardRepo.updateByPrimaryKeyHints(card, new Hints<Card>().ignoreNullValue(false));
            }
        }
    }
}
