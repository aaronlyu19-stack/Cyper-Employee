package cn.caijiajia.customercenter.card.repository;

import cn.caijiajia.customercenter.base.req.card.CardMobileUpdateReq;
import cn.caijiajia.customercenter.base.resp.CardDto;
import cn.caijiajia.customercenter.card.mapper.CardMapper;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * card 表数据操作
 *
 * @author 黄昊
 * @date 2024/4/29 2:37 PM
 */
@Repository
public class CardRepo extends BaseRepository<Card, CardMapper> {

    @Resource
    private ModelMapper modelMapper;

    /**
     * 根据卡号+uid获取卡信息。
     *
     * @param cardNo 指定的卡号，用于查询卡信息。
     * @return 返回一卡信息
     */
    public Card getCardByCardNo(String cardNo, String uid) {
        // 创建查询条件，指定查询条件为卡号等于传入的cardNo
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardNo, cardNo)
                .andEqual(Card::getUid, uid);

        // 根据条件查询所有匹配的卡信息并返回
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据cardNo查询不属于当前用户绑定的卡列表
     *
     * @param cardNo 卡号
     * @param uid    用户id
     * @return 不属于当前用户绑定的卡列表
     */
    public List<Card> getCardByCardNoNotCurrUid(String cardNo, String uid) {
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardNo, cardNo).andNotEqual(Card::getUid, uid);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据卡号+uid获取本人卡信息。
     *
     * @param cardNo 指定的卡号，用于查询卡信息。
     * @return 返回一卡信息
     */
    public Card getOwnerCardByCardNo(String cardNo, String uid) {
        // 创建查询条件，指定查询条件为卡号等于传入的cardNo
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardNo, cardNo)
                .andEqual(Card::getUid, uid)
                .andEqual(Card::getOwner, true);

        // 根据条件查询所有匹配的卡信息并返回
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据卡号获取实名的卡
     *
     * @param cardNo 指定的卡号，用于查询卡信息。
     * @return 返回一卡信息
     */
    public Card getCardByCardNo(String cardNo) {
        // 创建查询条件，指定查询条件为卡号等于传入的cardNo
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardNo, cardNo)
                .andIsNotNull(Card::getCustomerNo)
                .andNotEqual(Card::getCustomerNo, "");

        return this.baseMapper.findOne(condition);
    }


    /**
     * 根据卡ID获取卡信息。
     *
     * @param cardId 卡的唯一标识符。
     * @return 如果找到匹配的卡信息，则返回该卡的Card对象；如果没有找到，则返回null。
     */
    public Card getCardByCardId(String cardId) {

        // 创建查询条件，指定查询的条件为卡ID等于传入的cardId
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardId, cardId);
        return this.baseMapper.findOne(condition);

    }

    /**
     * 根据卡号、用户ID和客户号获取卡片信息。
     *
     * @param cardNo     卡号，用于查询卡片的唯一标识。
     * @param uid        用户ID，可选参数，用于进一步筛选卡片。
     * @param customerNo 客户号，可选参数，用于进一步筛选卡片。
     * @return 如果找到匹配的卡片信息，则返回卡片对象；如果没有找到，则返回null。
     */
    public Card getCard(String cardNo, String uid, String customerNo, Boolean withPre) {

        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardNo, cardNo);
        if (StringUtils.isNotBlank(uid)) {
            condition.and().andEqual(Card::getUid, uid);
        }
        if (StringUtils.isNotBlank(customerNo)) {
            condition.and().andEqual(Card::getCustomerNo, customerNo);
        }
        if (BooleanUtils.isFalse(withPre)) {
            condition.and().andIsNotNull(Card::getCustomerNo);
            condition.and().andNotEqual(Card::getCustomerNo, "");
        }
        List<Card> cardList = this.baseMapper.findAllByCondition(condition);
        return cardList.stream()
                .max(Comparator.comparing(Card::getUpdatedAt))
                .orElse(null);
    }

    /**
     * 根据用户ID和指定条件获取卡片信息列表。
     *
     * @param uid        用户唯一标识。
     * @param customerNo 客户号，可选参数
     * @param cardTypes  卡片类型列表，可选参数，用于筛选指定类型的卡片。
     * @param withPre    是否查询预绑卡 可选参数。
     * @return 返回符合条件的卡片信息列表。
     */
    public List<Card> getCardByUid(String uid, String customerNo, List<String> cardTypes, Boolean withPre) {

        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getUid, uid);

        // 卡类型过滤
        if (CollectionUtils.isNotEmpty(cardTypes)) {
            condition.and().andIn(Card::getCardType, cardTypes);
        }

        if (StringUtils.isNotBlank(customerNo)) {
            condition.and().andEqual(Card::getCustomerNo, customerNo);
        }
        if (BooleanUtils.isFalse(withPre)) {
            // 如果withPre为false，查询客户号不未空的用户（即实名用户）
            condition.and().andIsNotNull(Card::getCustomerNo);
            condition.and().andNotEqual(Card::getCustomerNo, "");
        }

        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据卡ID列表获取的卡信息列表。
     *
     * @param cardIds 卡ID的列表，用于查询特定卡信息。
     * @return 返回一个卡信息的列表
     */
    public List<Card> getCardByCardIds(List<String> cardIds) {
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andIn(Card::getCardId, cardIds);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 更新卡绑定的手机号码。
     *
     * @param cardMobileUpdateReq 更新的卡ID和新的手机号码的信息。
     * @return 返回更新成功的记录数。
     */
    public int updateCardMobile(CardMobileUpdateReq cardMobileUpdateReq) {
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardId, cardMobileUpdateReq.getCardId());
        Card card = new Card();
        card.setMobile(cardMobileUpdateReq.getMobile());
        return this.baseMapper.update(card, condition);
    }

    /**
     * by 主键id删除卡信息
     *
     * @param id 主键id
     */
    public void delete(Long id) {
        this.baseMapper.deleteByPrimaryKey(id);
    }

    /**
     * 根据主键更新卡信息
     *
     * @param cardDto 要更新的卡信息
     */
    public void updateCard(CardDto cardDto) {
        Card card = new Card();
        modelMapper.map(cardDto, card);
        this.baseMapper.updateByPrimaryKey(card);
    }

    /**
     * 根据指定的用户ID（uid）获取该用户未实名认证的卡信息列表。
     *
     * @param uid 用户的唯一标识符。
     * @return 返回未实名认证卡信息的列表
     */
    public List<Card> getUnRealNameCardsByUid(String uid) {
        // 创建查询条件，指定查询uid属于给定uid集合且customerNo不为空的Card记录
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getUid, uid);
        condition.and().andIsNull(Card::getCustomerNo)
                .orEqual(Card::getCustomerNo, "");
        // 根据条件查询并返回所有匹配的Card记录
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据指定的用户ID（uid）获取该用户卡信息列表。
     *
     * @param uid 用户的唯一标识符。
     * @return 返回卡信息列表
     */
    public List<Card> getAllCardByUid(String uid) {
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getUid, uid);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据卡id删除原始卡信息。
     *
     * @param cardId 需要删除的卡片的卡id。
     */
    public void deleteByCardId(String cardId) {
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardId, cardId);
        this.baseMapper.delete(condition);
    }

    /**
     * 根据卡号和用户ID获取卡信息列表。
     *
     * @param cardNo 卡号
     * @param uid    用户id
     * @return 符合条件的卡列表
     */
    public List<Card> getCardsByCardNo(String cardNo, String uid) {
        // 创建查询条件，指定查询条件为卡号等于传入的cardNo
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardNo, cardNo)
                .andEqual(Card::getUid, uid);

        // 根据条件查询所有匹配的卡信息并返回
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * by cardid删除卡信息
     *
     * @param cardId 卡id
     */
    public void deleteByCardid(String cardId) {
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getCardId, cardId);
        this.baseMapper.delete(condition);
    }

    /**
     * 获取卡信息列表，根据指定范围内的ID范围。
     *
     * @param minId 最小id
     * @param maxId 最大id
     * @return 返回符合条件的卡列表
     */
    public List<Card> getCardBetweenId(Long minId, Long maxId) {
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andBetween(Card::getId, minId, maxId);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据ids获取卡列表信息
     *
     * @param idList 需要查询的id列表
     * @return 卡信息
     */
    public List<Card> getCardByIds(List<Long> idList) {
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andIn(Card::getId, idList);
        return this.baseMapper.findAllByCondition(condition);
    }
    /**
     * 获取未实名的卡片列表
     * @param minId 分页查询的起始ID
     * @param pageSize 每页查询的数量
     * @param from 更新时间范围的开始时间
     * @param to 更新时间范围的结束时间
     * @return 符合条件的卡片列表
     */
    public List<Card> getUnRealCard(Integer minId, Integer pageSize, Date from, Date to){
        Condition<Card> condition = new Condition<>(Card.class);
        condition
                .and().andGreaterThan(Card::getId, minId)
                .andBetween(Card::getUpdatedAt, from, to);
        condition
                .and().andIsNull(Card::getCustomerNo)
                .orEqual(Card::getCustomerNo, "");


        // 设置查询的分页限制
        Hints<CardBin> hints = new Hints<>();
        hints.limit(pageSize);

        // 根据条件和分页限制查询
        return this.baseMapper.findAllByConditionHints(condition, hints);
    }


}
