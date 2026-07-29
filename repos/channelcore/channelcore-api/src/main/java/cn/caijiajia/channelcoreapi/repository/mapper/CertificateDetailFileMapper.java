package cn.caijiajia.channelcoreapi.repository.mapper;

import java.util.List;

import org.apache.ibatis.annotations.*;

import cn.caijiajia.channelcoreapi.repository.po.CertificateDetailFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 凭证记录表
 *
 * @author wangtaotao
 * @date 2025-11-20
 */
@Mapper
public interface CertificateDetailFileMapper extends BaseMapper<CertificateDetailFile> {

    /**
     * 基于uk主键进行批量插入或更新操作
     * <p>
     * 注意: 数据长度小于两千
     *
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    @Insert("<script> "
            + "INSERT INTO certificate_detail_file (batch_no,channel,biz_serial,uid,bill_no,bank,certificate_type,bucket_name,file_path,line_no,code,message) "
            + " VALUES "
            + "<foreach collection='list' item='item' separator=','>"
            + "(#{item.batchNo}, #{item.channel}, #{item.bizSerial}, #{item.uid}, #{item.billNo}, #{item.bank}, #{item.certificateType}, #{item.bucketName}, #{item.filePath}, #{item.lineNo}, #{item.code}, #{item.message})"
            + "</foreach>"
            + " ON DUPLICATE KEY UPDATE "
            + " file_path = VALUES(file_path), code = VALUES(code), message = VALUES(message), updated_at = CURRENT_TIMESTAMP"
            + "</script>")
    int batchInsertonDupkeyUpd(@Param("list") List<CertificateDetailFile> detail);

    /**
     * 根据条件查询凭证记录
     *
     * @param batchNo         批次号
     * @param channel         渠道
     * @param certificateType 凭证类型
     * @param bizSerial       业务流水号
     * @return 凭证记录列表
     */
    @Select("<script> select * from certificate_detail_file where " +
            "batch_no = #{batchNo} " +
            "and channel = #{channel} " +
            "<if test='certificateType != null'>" +
            "and certificate_type = #{certificateType} " +
            "</if>" +
            "<if test='bizSerial != null'>" +
            "and biz_serial = #{bizSerial} " +
            "</if>" +
            "order by id asc </script>")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "batchNo", column = "batch_no"),
            @Result(property = "channel", column = "channel"),
            @Result(property = "bizSerial", column = "biz_serial"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "billNo", column = "bill_no"),
            @Result(property = "bank", column = "bank"),
            @Result(property = "certificateType", column = "certificate_type"),
            @Result(property = "bucketName", column = "bucket_name"),
            @Result(property = "filePath", column = "file_path"),
            @Result(property = "lineNo", column = "line_no"),
            @Result(property = "code", column = "code"),
            @Result(property = "message", column = "message"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at"),
    })
    List<CertificateDetailFile> queryCertificateDetailFile(@Param("batchNo") String batchNo,
                                                           @Param("channel") String channel,
                                                           @Param("certificateType") String certificateType,
                                                           @Param("bizSerial") String bizSerial);

}