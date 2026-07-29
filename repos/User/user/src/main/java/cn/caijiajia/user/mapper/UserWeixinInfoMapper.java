package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserWeixinInfo;
import cn.caijiajia.user.domain.UserWeixinInfoExample;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserWeixinInfoMapper {
    int countByExample(UserWeixinInfoExample example);

    int deleteByExample(UserWeixinInfoExample example);

    @Delete({
        "delete from `user_weixin_info`",
        "where `id` = #{id,jdbcType=INTEGER}"
    })
    int deleteByPrimaryKey(Integer id);

    @Insert({
        "insert into `user_weixin_info` (`open_id`, `union_id`, ",
        "`uid`, `user_info`, `created_at`, ",
        "`updated_at`, `bind_at`, ",
        "`bind_status`)",
        "values (#{openId,jdbcType=VARCHAR}, #{unionId,jdbcType=VARCHAR}, ",
        "#{uid,jdbcType=VARCHAR}, #{userInfo,jdbcType=VARCHAR}, #{createdAt,jdbcType=TIMESTAMP}, ",
        "#{updatedAt,jdbcType=TIMESTAMP}, #{bindAt,jdbcType=TIMESTAMP}, ",
        "#{bindStatus,jdbcType=BIT})"
    })
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(UserWeixinInfo record);

    int insertSelective(UserWeixinInfo record);

    List<UserWeixinInfo> selectByExample(UserWeixinInfoExample example);

    @Select({
        "select",
        "`id`, `open_id`, `union_id`, `uid`, `user_info`, `created_at`, `updated_at`, ",
        "`bind_at`, `bind_status`",
        "from `user_weixin_info`",
        "where `id` = #{id,jdbcType=INTEGER}"
    })
    @ResultMap("BaseResultMap")
    UserWeixinInfo selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("record") UserWeixinInfo record, @Param("example") UserWeixinInfoExample example);

    int updateByExample(@Param("record") UserWeixinInfo record, @Param("example") UserWeixinInfoExample example);

    int updateByPrimaryKeySelective(UserWeixinInfo record);

    @Update({
        "update `user_weixin_info`",
        "set `open_id` = #{openId,jdbcType=VARCHAR},",
          "`union_id` = #{unionId,jdbcType=VARCHAR},",
          "`uid` = #{uid,jdbcType=VARCHAR},",
          "`user_info` = #{userInfo,jdbcType=VARCHAR},",
          "`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
          "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP},",
          "`bind_at` = #{bindAt,jdbcType=TIMESTAMP},",
          "`bind_status` = #{bindStatus,jdbcType=BIT}",
        "where `id` = #{id,jdbcType=INTEGER}"
    })
    int updateByPrimaryKey(UserWeixinInfo record);
}