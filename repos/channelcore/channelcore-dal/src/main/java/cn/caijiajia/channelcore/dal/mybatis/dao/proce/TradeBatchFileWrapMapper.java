package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchFileMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 批次文件
 *
 * @author caijiajia
 */
@Mapper
public interface TradeBatchFileWrapMapper extends TradeBatchFileMapper {

    /**
     * 根据渠道、文件类型、批次号查询
     *
     * @param channel  渠道
     * @param fileType 文件类型
     * @param batchNo  批次号
     * @return 批次文件列表
     */
    @Select("select * from bus_trade_batch_file  where channel = #{channel} AND file_type = #{fileType} AND batch_no = #{batchNo}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchFileMapper.BaseResultMap")
    List<TradeBatchFile> findAllByChannelAndFileTypeAndBatchNo(@Param("channel") String channel,
                                                               @Param("fileType") String fileType, @Param("batchNo") String batchNo);


    /**
     * 根据渠道、文件类型查询
     *
     * @param channel  渠道
     * @param fileType 文件类型
     * @return 批次文件列表
     */
    @Select("select * from bus_trade_batch_file  where channel = #{channel} AND file_type = #{fileType} ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchFileMapper.BaseResultMap")
    List<TradeBatchFile> findAllByChannelAndFileType(@Param("channel") String channel,
                                                     @Param("fileType") String fileType);

    /**
     * 根据渠道、文件类型、批次号、文件uuid查询
     *
     * @param channel  渠道
     * @param fileType 文件类型
     * @param batchNo  批次号
     * @param fileUuid 文件uuid
     * @return 批次文件列表
     */
    @Select("select * from bus_trade_batch_file  where channel = #{channel} AND file_type = #{fileType} AND batch_no = #{batchNo} AND file_uuid = #{fileUuid} ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchFileMapper.BaseResultMap")
    List<TradeBatchFile> findAllByChannelAndFileTypeAndBatchNoAndFileUuid(@Param("channel") String channel,
                                                                          @Param("fileType") String fileType,
                                                                          @Param("batchNo") String batchNo,
                                                                          @Param("fileUuid") String fileUuid);

    /**
     * 根据渠道、批次号查询
     *
     * @param channel 渠道
     * @param batchNo 批次号
     * @return 批次文件列表
     */
    @Select("select * from bus_trade_batch_file  where channel = #{channel} AND batch_no = #{batchNo}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchFileMapper.BaseResultMap")
    List<TradeBatchFile> findAllByChannelAndBatchNo(@Param("channel") String channel, @Param("batchNo") String batchNo);

    /**
     * 根据渠道、文件类型、输入方式查询最新一条
     *
     * @param channel       渠道
     * @param fileType      文件类型
     * @param fileTransfer  输入方式
     * @param processStatus 处理状态
     * @return 批次文件
     */
    @Select("select * from bus_trade_batch_file  where channel = #{channel} AND file_type = #{fileType} AND file_transfer = #{fileTransfer} AND process_status = #{processStatus} order by id desc limit 1")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.TradeBatchFileMapper.BaseResultMap")
    TradeBatchFile findLastByChannelAndFileTypeAndFileTransfer(@Param("channel") String channel,
                                                               @Param("fileType") String fileType,
                                                               @Param("fileTransfer") String fileTransfer,
                                                               @Param("processStatus") String processStatus);
}