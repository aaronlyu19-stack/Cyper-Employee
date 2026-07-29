package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author xiayu
 */
@Mapper
public interface BindCardMapper {
    int insert(BindCard record);

    int insertSelective(BindCard record);

    BindCard selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(BindCard record);

    int updateByPrimaryKey(BindCard record);
}