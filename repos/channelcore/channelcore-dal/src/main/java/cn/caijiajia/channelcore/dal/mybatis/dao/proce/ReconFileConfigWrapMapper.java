package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.ReconFileConfigMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/5/10 17:42
 */
public interface ReconFileConfigWrapMapper extends ReconFileConfigMapper {

    @Select({"select * from recon_file_config",
            "where `channel` = #{channel,jdbcType=VARCHAR}"})
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.ReconFileConfigMapper.BaseResultMap")
    List<ReconFileConfig> queryByChannel(@Param("channel") String channel);


    @Select({"select * from recon_file_config",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `file_type` = #{fileType,jdbcType=VARCHAR}"})
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.ReconFileConfigMapper.BaseResultMap")
    ReconFileConfig queryByChannelAndFileType(@Param("channel") String channel,@Param("fileType") String fileType);

}
