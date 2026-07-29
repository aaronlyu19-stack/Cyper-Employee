package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchDetailFileMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;

@Mapper
public interface TradeBatchDetailFileWrapMapper extends TradeBatchDetailFileMapper {

	@Select("select * from bus_trade_batch_detail_file  where channel = #{channel} AND batch_no = #{batchNo}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchDetailFileMapper.BaseResultMap")
	List<TradeBatchDetailFile> findAllByChannelAndBatchNo(@Param("channel")String channel,
    		@Param("batchNo")String batchNo);
	
	@Select("select * from bus_trade_batch_detail_file  where channel = #{channel} AND batch_uuid = #{batchUuid} ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchDetailFileMapper.BaseResultMap")
	List<TradeBatchDetailFile> findAllByChannelAndBatchUuid(@Param("channel")String channel,
    		@Param("batchUuid")String batchUuid);
}