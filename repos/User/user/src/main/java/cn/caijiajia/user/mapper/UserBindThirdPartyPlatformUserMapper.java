package cn.caijiajia.user.mapper;

import cn.caijiajia.user.common.resp.WeixinUserInfoResp;
import cn.caijiajia.user.domain.UserBindThirdPartyPlatformUser;
import cn.caijiajia.user.domain.UserBindThirdPartyPlatformUserExample;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserBindThirdPartyPlatformUserMapper {
    int countByExample(UserBindThirdPartyPlatformUserExample example);

    int deleteByExample(UserBindThirdPartyPlatformUserExample example);

    @Delete({
            "delete from `user_bind_third_party_platform_user`",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    int deleteByPrimaryKey(Long id);

    @Insert({
            "insert into `user_bind_third_party_platform_user` (`uid`, `third_party_platform`, ",
            "`app_type`, `open_id`, ",
            "`bind_status`, `bind_at`, ",
            "`created_at`, `updated_at`)",
            "values (#{uid,jdbcType=VARCHAR}, #{thirdPartyPlatform,jdbcType=VARCHAR}, ",
            "#{appType,jdbcType=VARCHAR}, #{openId,jdbcType=VARCHAR}, ",
            "#{bindStatus,jdbcType=VARCHAR}, #{bindAt,jdbcType=TIMESTAMP}, ",
            "#{createdAt,jdbcType=TIMESTAMP}, #{updatedAt,jdbcType=TIMESTAMP})"
    })
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(UserBindThirdPartyPlatformUser record);

    int insertSelective(UserBindThirdPartyPlatformUser record);

    List<UserBindThirdPartyPlatformUser> selectByExample(UserBindThirdPartyPlatformUserExample example);

    @Select({
            "select",
            "`id`, `uid`, `third_party_platform`, `app_type`, `open_id`, `bind_status`, `bind_at`, ",
            "`created_at`, `updated_at`",
            "from `user_bind_third_party_platform_user`",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("BaseResultMap")
    UserBindThirdPartyPlatformUser selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UserBindThirdPartyPlatformUser record, @Param("example") UserBindThirdPartyPlatformUserExample example);

    int updateByExample(@Param("record") UserBindThirdPartyPlatformUser record, @Param("example") UserBindThirdPartyPlatformUserExample example);

    int updateByPrimaryKeySelective(UserBindThirdPartyPlatformUser record);

    @Update({
            "update `user_bind_third_party_platform_user`",
            "set `uid` = #{uid,jdbcType=VARCHAR},",
            "`third_party_platform` = #{thirdPartyPlatform,jdbcType=VARCHAR},",
            "`app_type` = #{appType,jdbcType=VARCHAR},",
            "`open_id` = #{openId,jdbcType=VARCHAR},",
            "`bind_status` = #{bindStatus,jdbcType=VARCHAR},",
            "`bind_at` = #{bindAt,jdbcType=TIMESTAMP},",
            "`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
            "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP}",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(UserBindThirdPartyPlatformUser record);

    List<WeixinUserInfoResp> selectBindInfoByAppTypeAndUid(@Param("thirdPartyPlatform") String thirdPartyPlatform, @Param("appType") String appType, @Param("uid") String uid);

    List<WeixinUserInfoResp> selectBindInfoByAppTypeAndUnionId(@Param("thirdPartyPlatform") String thirdPartyPlatform, @Param("appType") String appType, @Param("unionId") String unionId);

    List<WeixinUserInfoResp> selectBindInfoByAppTypeAndUnionIds(@Param("thirdPartyPlatform") String thirdPartyPlatform, @Param("appType") String appType, @Param("unionIds") List<String> unionIds);

    List<WeixinUserInfoResp> selectBindInfoByAppTypeAndUnionidAndUid(@Param("thirdPartyPlatform") String thirdPartyPlatform, @Param("appType") String appType, @Param("unionId") String unionId, @Param("uid") String uid);

}