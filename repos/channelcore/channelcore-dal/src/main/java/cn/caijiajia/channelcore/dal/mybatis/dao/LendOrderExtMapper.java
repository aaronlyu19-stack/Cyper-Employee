package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
@Mapper
public interface LendOrderExtMapper{
    int insert(LendOrderExt record);

    int insertSelective(LendOrderExt record);

    LendOrderExt selectByPrimaryKey(Long id);

    int updateByPrimaryKey(LendOrderExt record);

    List<LendOrderExt> queryByOrderNos(@Param("orderNos")List<String> orderNos);

    List<LendOrderExt> queryLendOrderExts(@Param("channel")String channel, @Param("status")String status,
                                          @Param("startTime")Date startTime, @Param("endTime")Date endTime,
                                          @Param("startId")Long startId, @Param("limits")Integer limits);
}