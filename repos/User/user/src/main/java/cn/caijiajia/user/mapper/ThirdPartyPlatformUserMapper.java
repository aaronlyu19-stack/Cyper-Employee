package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.ThirdPartyPlatformUser;
import cn.caijiajia.user.domain.ThirdPartyPlatformUserExample;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ThirdPartyPlatformUserMapper {
    int countByExample(ThirdPartyPlatformUserExample example);

    int deleteByExample(ThirdPartyPlatformUserExample example);

    @Delete({
        "delete from `third_party_platform_user`",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int deleteByPrimaryKey(Long id);

    @Insert({
        "insert into `third_party_platform_user` (`third_party_platform`, `app_type`, ",
        "`app_id`, `open_id`, `union_id`, ",
        "`uid`, `status`, `user_setting`, ",
        "`created_at`, `updated_at`, ",
        "`user_info`)",
        "values (#{thirdPartyPlatform,jdbcType=VARCHAR}, #{appType,jdbcType=VARCHAR}, ",
        "#{appId,jdbcType=VARCHAR}, #{openId,jdbcType=VARCHAR}, #{unionId,jdbcType=VARCHAR}, ",
        "#{uid,jdbcType=VARCHAR}, #{status,jdbcType=VARCHAR}, #{userSetting,jdbcType=VARCHAR}, ",
        "#{createdAt,jdbcType=TIMESTAMP}, #{updatedAt,jdbcType=TIMESTAMP}, ",
        "#{userInfo,jdbcType=LONGVARCHAR})"
    })
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(ThirdPartyPlatformUser record);

    int insertSelective(ThirdPartyPlatformUser record);

    List<ThirdPartyPlatformUser> selectByExampleWithBLOBs(ThirdPartyPlatformUserExample example);

    List<ThirdPartyPlatformUser> selectByExample(ThirdPartyPlatformUserExample example);

    @Select({
        "select",
        "`id`, `third_party_platform`, `app_type`, `app_id`, `open_id`, `union_id`, `uid`, ",
        "`status`, `user_setting`, `created_at`, `updated_at`, `user_info`",
        "from `third_party_platform_user`",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("ResultMapWithBLOBs")
    ThirdPartyPlatformUser selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") ThirdPartyPlatformUser record, @Param("example") ThirdPartyPlatformUserExample example);

    int updateByExampleWithBLOBs(@Param("record") ThirdPartyPlatformUser record, @Param("example") ThirdPartyPlatformUserExample example);

    int updateByExample(@Param("record") ThirdPartyPlatformUser record, @Param("example") ThirdPartyPlatformUserExample example);

    int updateByPrimaryKeySelective(ThirdPartyPlatformUser record);

    @Update({
        "update `third_party_platform_user`",
        "set `third_party_platform` = #{thirdPartyPlatform,jdbcType=VARCHAR},",
          "`app_type` = #{appType,jdbcType=VARCHAR},",
          "`app_id` = #{appId,jdbcType=VARCHAR},",
          "`open_id` = #{openId,jdbcType=VARCHAR},",
          "`union_id` = #{unionId,jdbcType=VARCHAR},",
          "`uid` = #{uid,jdbcType=VARCHAR},",
          "`status` = #{status,jdbcType=VARCHAR},",
          "`user_setting` = #{userSetting,jdbcType=VARCHAR},",
          "`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
          "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP},",
          "`user_info` = #{userInfo,jdbcType=LONGVARCHAR}",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKeyWithBLOBs(ThirdPartyPlatformUser record);

    @Update({
        "update `third_party_platform_user`",
        "set `third_party_platform` = #{thirdPartyPlatform,jdbcType=VARCHAR},",
          "`app_type` = #{appType,jdbcType=VARCHAR},",
          "`app_id` = #{appId,jdbcType=VARCHAR},",
          "`open_id` = #{openId,jdbcType=VARCHAR},",
          "`union_id` = #{unionId,jdbcType=VARCHAR},",
          "`uid` = #{uid,jdbcType=VARCHAR},",
          "`status` = #{status,jdbcType=VARCHAR},",
          "`user_setting` = #{userSetting,jdbcType=VARCHAR},",
          "`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
          "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP}",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(ThirdPartyPlatformUser record);
}