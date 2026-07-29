package cn.caijiajia.customercenter.card.repository;

import cn.caijiajia.customercenter.card.mapper.CardBinMapper;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * card_bin表数据操作
 *
 * @author 黄昊
 * @date 2024/4/29 2:38 PM
 */
@Repository
public class CardBinRepo extends BaseRepository<CardBin, CardBinMapper> {


    /**
     * 获取卡号BIN信息列表valid=1、分页查询，返回卡号BIN限制信息列表，从startIndex开始，取limitSize条记录
     *
     * @param startIndex 开始索引，用于分页查询的起始位置。
     * @param limitSize  查询限制数量，用于分页查询时指定每页的记录数。
     * @return 返回卡号BIN限制信息的列表。
     */
    public List<CardBin> getCardBinPage(Integer startIndex, Integer limitSize) {

        // 创建查询条件，指定有效状态为1
        Condition<CardBin> condition = new Condition<>(CardBin.class);
        condition.and().andEqual(CardBin::getValid, 1);

        // 设置查询的分页限制
        Hints<CardBin> hints = new Hints<>();
        hints.limit(startIndex, limitSize);

        // 根据条件和分页限制查询所有卡号BIN限制信息
        return this.baseMapper.findAllByConditionHints(condition, hints);
    }


    /**
     * 根据卡BIN 和卡号长度查询cardBin信息。
     *
     * @param cardBin    卡号的前六位，用于查询对应的BIN信息。
     * @param cardLength 卡号的长度，用于查询条件之一，确保BIN信息的准确性。
     * @return 返回CardBin对象，包含查询到的BIN限制信息；如果未找到匹配信息，则返回null。
     * 此方法首先构建查询条件，包括卡号的前六位（cardBin）、卡号长度（cardLength）以及有效状态为1。
     * 然后根据这些条件从数据库中查询所有符合条件的BIN信息。
     * 最后，如果查询结果非空，则返回第一个查询结果；如果为空，则返回null。
     */
    public CardBin getCardBin(String cardBin, Integer cardLength) {

        // 创建查询条件，指定有效状态为1，同时匹配卡号的前六位和卡号长度
        Condition<CardBin> condition = new Condition<>(CardBin.class);
        condition.and().andEqual(CardBin::getValid, 1)
                .andEqual(CardBin::getCardBin, cardBin)
                .andEqual(CardBin::getLength, cardLength);

        // 根据条件查询符合条件的卡号BIN信息
        return this.baseMapper.findOne(condition);
    }


    /**
     * 根据提供的条件获取卡号BIN信息列表。
     *
     * @param possibleBins   可能的卡号BIN列表，即需要查询的卡号前缀集合。
     * @param cardType       卡的类型，用于筛选特定类型的卡片。
     * @param validateLength 是否验证卡号长度，如果为true，则只返回与输入卡号长度相等的BIN信息。
     * @param cardNo         输入的卡号，用于验证长度或直接查询（如果validateLength为true）。
     * @return CardBin列表，符合所有给定条件的BIN信息。
     */
    public List<CardBin> getCardBin(List<String> possibleBins, String cardType, Boolean validateLength, String cardNo) {
        Condition<CardBin> condition = new Condition<>(CardBin.class);
        condition.and().andIn(CardBin::getCardBin, possibleBins)
                .andEqual(CardBin::getValid, 1);
        if (StringUtils.isNotBlank(cardType)) {
            condition.and().andEqual(CardBin::getCardType, cardType);
        }
        if (BooleanUtils.isTrue(validateLength)) {
            condition.and().andEqual(CardBin::getLength, cardNo.length());
        }
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据银行名称查找其所属的上级银行编号。
     *
     * @param cleanBankName 清洗后的银行名称
     * @return CardBin对象，包含银行名称和对应的上级银行编号。如果找不到对应记录，返回null。
     */
    public CardBin findSupernetBankNoByBankName(String cleanBankName) {
        Condition<CardBin> condition = new Condition<>(CardBin.class);
        condition.and().andEqual(CardBin::getBankName, cleanBankName)
                .andIsNotNull(CardBin::getSupernetBankNo);
        return this.baseMapper.findOne(condition);
    }

}
