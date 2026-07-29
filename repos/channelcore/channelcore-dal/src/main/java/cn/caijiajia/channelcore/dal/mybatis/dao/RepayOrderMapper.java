package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface RepayOrderMapper {
    int insert(RepayOrder record);

    int insertSelective(RepayOrder record);

    RepayOrder selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(RepayOrder record);

    int updateByPrimaryKeyWithBLOBs(RepayOrder record);

    int updateByPrimaryKey(RepayOrder record);

    List<RepayOrder> queryRepayOrdersByOrderNos(@Param("orderNos")List<String> orderNos);

    List<RepayOrder> queryRepayOrders(@Param("channel")String channel, @Param("status")String status,
                                      @Param("startTime")Date startTime, @Param("endTime")Date endTime,
                                      @Param("startId")Long startId, @Param("limits")Integer limits);
}