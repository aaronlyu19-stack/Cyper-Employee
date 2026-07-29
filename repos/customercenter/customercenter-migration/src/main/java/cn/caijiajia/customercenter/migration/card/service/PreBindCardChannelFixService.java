package cn.caijiajia.customercenter.migration.card.service;

import cn.caijiajia.customercenter.base.enums.datamove.AllCardChannelEnums;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.po.CardChannel;
import cn.caijiajia.customercenter.card.repository.CardChannelRepo;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.migration.card.po.PreBindCard;
import cn.caijiajia.customercenter.migration.card.repository.PreBindCardRepo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.repository.UserDelRepo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author 黄昊
 * @date 2024/9/3 9:53 AM
 */
@Slf4j
@Service
public class PreBindCardChannelFixService implements IDataSynHandle<PreBindCard> {

    @Resource
    private PreBindCardRepo preBindCardRepo;

    @Resource
    private CardRepo cardRepo;

    @Resource
    private CardChannelRepo cardChannelRepo;

    @Resource
    private UserDelRepo userDelRepo;

    @Override
    public List<PreBindCard> fetchData(Long minId, Long maxId) {
        if (Objects.isNull(minId) || Objects.isNull(maxId) || minId > maxId) {
            return new ArrayList<>();
        }
        // 查询preBindCard原表数据
        return preBindCardRepo.findMoveData(minId, maxId);
    }

    @Override
    public boolean synData(PreBindCard data) throws SkipSynException {

        // 查询该卡是否是card写入，如果是则不处理
        Card card = cardRepo.getOwnerCardByCardNo(data.getCardNo(), data.getUid());
        if (Objects.nonNull(card)) {
            return true;
        }

        // 如果当前预绑卡是解绑卡状态，无需处理
        if (BooleanUtils.isFalse(data.getBindStatus())) {
            return true;
        }

        // 如果该卡在客户中心表中不存在，不需处理（说明在跑预绑卡表时，未通过相关校验）
        String cardId = data.getCardId().replace("PRE-", "");
        Card preCard = cardRepo.getCardByCardId(cardId);
        if (Objects.isNull(preCard)) {
            return true;
        }

        // 处理绑定渠道
        if (BooleanUtils.isTrue(data.getBindStatus()) && StringUtils.isBlank(data.getFunction())) {
            // 查询该卡是否有绑定HB如果没有，则默认给还呗绑定渠道
            CardChannel cardChannel = cardChannelRepo.getCardChannel(cardId, AllCardChannelEnums.HB.name());
            if (Objects.nonNull(cardChannel)) {
                return true;
            } else {
                CardChannel channel = new CardChannel();
                channel.setCardId(cardId);
                channel.setUid(data.getUid());
                channel.setBindChannel(AllCardChannelEnums.HB.name());
                // 迁移过来的数据都为true
                channel.setValid(true);
                channel.setCreatedAt(data.getCreatedAt());
                channel.setUpdatedAt(data.getUpdatedAt());
                cardChannelRepo.save(channel);
            }
        }
        return true;
    }
}
