package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.SensitiveCusMobMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.SensitiveCusMob;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

/**
 * @author wuxiaoxing
 * @date 2023/6/29 16:54
 */
@Mapper
public interface SensitiveCusMobWrapMapper extends SensitiveCusMobMapper {
    @Select("select * from sensitive_cus_mob where mob_md5 = #{mobMd5} order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.SensitiveCusMobMapper.BaseResultMap")
    SensitiveCusMob queryByMobMd5(@Param("mobMd5") String mobMd5);
}
