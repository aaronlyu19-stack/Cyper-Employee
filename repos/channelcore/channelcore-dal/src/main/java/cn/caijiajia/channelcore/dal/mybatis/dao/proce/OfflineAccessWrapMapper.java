package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.OfflineAccessMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.OfflineAccess;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 离线撞库
 *
 * @author wuxiaoxing
 * @date 2025/2/21 17:04
 */
@Mapper
public interface OfflineAccessWrapMapper extends OfflineAccessMapper {

    /**
     * 根据状态查询数据
     *
     * @param batchNo 批次号
     * @param channel 渠道
     * @param limit   查询条数
     * @param startId 开始id
     * @param status  状态
     * @return 离线撞库数据
     */
    @Select("<script> select * from bus_offline_access where " +
            "channel = #{channel} and batch_no = #{batchNo} and id > #{startId} " +
            "<if test=\" status != null \"> and status = #{status} </if> " +
            "order by id asc limit #{limit} </script>")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.OfflineAccessMapper.BaseResultMap")
    List<OfflineAccess> queryDataByStatus(@Param("batchNo") String batchNo, @Param("channel") String channel,
                                          @Param("limit") Integer limit, @Param("startId") Long startId,
                                          @Param("status") String status);

    /**
     * 根据状态查询分片数据
     *
     * @param batchNo       批次号
     * @param channel       渠道
     * @param status        状态
     * @param shardingTotal 分片总数
     * @param shardingItem  分片序号
     * @param limit         查询条数
     * @return 离线撞库数据
     */
    @Select("<script> select * from bus_offline_access where " +
            "id % #{shardingTotal} = #{shardingItem} " +
            "and channel = #{channel} and batch_no = #{batchNo} " +
            "<if test=\" status != null \"> and status = #{status} </if> " +
            "order by id asc limit #{limit} </script>")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.OfflineAccessMapper.BaseResultMap")
    List<OfflineAccess> queryDataByStatusWithSharding(@Param("batchNo") String batchNo,
                                                      @Param("channel") String channel,
                                                      @Param("status") String status,
                                                      @Param("shardingTotal") Integer shardingTotal,
                                                      @Param("shardingItem") Integer shardingItem,
                                                      @Param("limit") Integer limit);

    /**
     * 更新状态和序列号
     *
     * @param id     主键 ID
     * @param status 状态
     * @param serial 流水号
     * @param msg    信息
     * @return 更新结果
     */
    @Update({
            "update bus_offline_access set status = #{status},serial = #{serial},msg = #{msg} ",
            "where id = #{id} "
    })
    int updateStatusAndSerialById(@Param("id") Long id, @Param("status") String status,
                                  @Param("serial") String serial, @Param("msg") String msg);

}
