package cn.caijiajia.customercenter.card.mapper;

import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 客户所有卡信息操作mapper，原则上不允许在service里裸用mapper
 *
 * @author 黄昊
 * @date 2024/4/23 14:13
 */
public interface CardMapper extends BaseMapper<Card> {
}
