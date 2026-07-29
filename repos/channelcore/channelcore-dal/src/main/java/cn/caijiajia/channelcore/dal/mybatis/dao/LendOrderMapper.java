package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
public interface LendOrderMapper {
    int insert(LendOrder record);

    int insertSelective(LendOrder record);

    LendOrder selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(LendOrder record);

    int updateByPrimaryKey(LendOrder record);

    List<LendOrder> queryListByCuidAndChannelAndStatus(@Param("cuid") String cuid, @Param("channel") String channel,
                                                       @Param("statusList") List<String> statusList);
    List<LendOrder> queryListByCuidAndChannelAndStatusAndSerials(@Param("cuid") String cuid, @Param("channel") String channel,
                                                       @Param("statusList") List<String> statusList,@Param("serials") List<String> serials);
}