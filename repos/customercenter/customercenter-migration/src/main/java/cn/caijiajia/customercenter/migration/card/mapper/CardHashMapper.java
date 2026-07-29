package cn.caijiajia.customercenter.migration.card.mapper;

import cn.caijiajia.customercenter.migration.customer.po.MigrationHash;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 客户中心，cardHash迁移mapper
 * @author 黄士民
 * @date 2024/8/17 15:06
 */
public interface CardHashMapper {

    @Select({"select uid, mobile, \n" +
            "certificate_no as certificateNo, \n" +
            "certificate_no_hash as certificateNoMd5, \n" +
            "mobile_hash as mobileMd5, \n" +
            "mobile_certificate_no_hash as mobileCertificateNoMd5, \n" +
            "created_at as createdAt, \n" +
            "updated_at as updatedAt from user_certificate_hash where id between ${minId} and ${maxId}"})
    List<MigrationHash> queryCardUserHashById(@Param("minId") Long minId, @Param("maxId") Long maxId);

    @Select({"select uid, mobile, \n" +
            "certificate_no as certificateNo, \n" +
            "certificate_no_hash as certificateNoMd5, \n" +
            "mobile_hash as mobileMd5, \n" +
            "mobile_certificate_no_hash as mobileCertificateNoMd5, \n" +
            "created_at as createdAt, \n" +
            "updated_at as updatedAt from user_certificate_hash where uid  = #{uid}"})
    MigrationHash queryCardUserHashByUid(@Param("uid") String uid);
}
