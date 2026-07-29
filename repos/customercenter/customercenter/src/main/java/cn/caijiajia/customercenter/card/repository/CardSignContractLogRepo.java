package cn.caijiajia.customercenter.card.repository;

import cn.caijiajia.customercenter.card.mapper.CardSignContractLogMapper;
import cn.caijiajia.customercenter.card.po.CardSignContractLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/5/31 9:47 AM
 */
@Repository
public class CardSignContractLogRepo extends BaseRepository<CardSignContractLog, CardSignContractLogMapper> {

    /**
     * 根据卡ID和协议模板查找协议信息
     *
     * @param cardId       卡的唯一标识符。
     * @param contractName 协议模板
     * @return 如果找到匹配的协议信息，则返回该日志对象；如果未找到，则返回null。
     */
    public CardSignContractLog findCardSignContractLog(String cardId, String contractName, String contractVersion) {
        Condition<CardSignContractLog> condition = new Condition<>(CardSignContractLog.class);
        condition.and().andEqual(CardSignContractLog::getCardId, cardId)
                .andEqual(CardSignContractLog::getContractName, contractName)
                .andEqual(CardSignContractLog::getContractVersion, contractVersion)
                .andEqual(CardSignContractLog::getValid, true);
        List<CardSignContractLog> cardSignContractLogList = this.baseMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(cardSignContractLogList)) {
            return null;
        }
        return cardSignContractLogList.get(0);
    }

    /**
     * 根据协议流水号查询协议签署log信息
     *
     * @param contractSerial 协议签署流水号
     * @return 协议签署log信息
     */
    public CardSignContractLog findCardSignContractLog(String contractSerial,String contractName) {
        Condition<CardSignContractLog> condition = new Condition<>(CardSignContractLog.class);
        condition.and().andEqual(CardSignContractLog::getContractSerial, contractSerial)
                .andEqual(CardSignContractLog::getContractName,contractName);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据协议流水号和协议模板名称查询协议签署log信息
     *
     * @param contractSerial 协议签署流水号
     * @param contractName   协议模板名称
     * @return 协议签约log
     */
    public List<CardSignContractLog> findCardSignContractLogs(String contractSerial, String contractName) {
        Condition<CardSignContractLog> condition = new Condition<>(CardSignContractLog.class);
        condition.and().andEqual(CardSignContractLog::getContractSerial, contractSerial).andEqual(CardSignContractLog::getContractName, contractName);
        return this.baseMapper.findAllByCondition(condition);
    }
}
