package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyFileMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;


@Mapper
public interface UserApplyFileWrapMapper extends UserApplyFileMapper {

    @Select("select * from bus_user_apply_file  where serial=#{serial} and channel=#{channel}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyFileMapper.BaseResultMap")
    List<UserApplyFile> findBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel);
    
    @Select("select * from bus_user_apply_file  where serial=#{serial} and channel=#{channel} and type=#{type}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyFileMapper.BaseResultMap")
    List<UserApplyFile> findBySerialAndChannelAndType(@Param("serial") String serial, @Param("channel") String channel, @Param("type") String type);

    @Select("select * from bus_user_apply_file  where cuid=#{cuid} and channel=#{channel}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyFileMapper.BaseResultMap")
    List<UserApplyFile> findByCuidAndChannel(@Param("cuid") String cuid, @Param("channel") String channel);

}