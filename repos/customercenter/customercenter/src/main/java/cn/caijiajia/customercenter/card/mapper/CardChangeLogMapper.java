package cn.caijiajia.customercenter.card.mapper;

import cn.caijiajia.customercenter.card.po.CardChangeLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 客户卡操作记录mapper，原则上不允许在service里裸用mapper
 *
 * @author 黄昊
 * @date 2024/4/23 14:13
 */
public interface CardChangeLogMapper extends BaseMapper<CardChangeLog> {
}
