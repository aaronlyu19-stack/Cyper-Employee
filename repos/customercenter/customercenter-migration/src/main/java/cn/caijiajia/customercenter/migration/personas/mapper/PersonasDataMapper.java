package cn.caijiajia.customercenter.migration.personas.mapper;

import cn.caijiajia.customercenter.migration.customer.po.MigrationAddressParseInfo;
import cn.caijiajia.customercenter.migration.customer.po.MigrationContactCollection;
import cn.caijiajia.customercenter.migration.customer.po.MigrationHash;
import cn.caijiajia.customercenter.migration.customer.po.MigrationSupplementInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * personas数据库操作mapper
 *
 * @author 黄士民
 * @date 2024/6/27 15:08
 */
public interface PersonasDataMapper {

    /**
     * 根据id查询用户号码服务信息
     *
     * @param tableName 表名
     * @param id        主键
     * @return
     */
    @Select({"select uid, \n" +
            "phone as mobile, \n" +
            "phone_md5 as mobileMd5, \n" +
            "phone_sha256 as mobileSha256, \n" +
            "phone_category as phoneCategory,\n" +
            "phone_type as phoneType,\n" +
            "case\n" +
            "when source_scene = 'SOURCE_SCENE_1' then 'SOURCE_SCENE_MANUALREVIEW_COLLECTION'\n" +
            "when source_scene = 'SOURCE_SCENE_2' then 'SOURCE_SCENE_RECALL_COLLECTION'\n" +
            "when source_scene = 'SOURCE_SCENE_3' then 'SOURCE_SCENE_CUSTOMERSERVICE_COLLECTION'\n" +
            "when source_scene = 'SOURCE_SCENE_4' then 'SOURCE_SCENE_FIRSTApplication_CONTACT'\n" +
            "when source_scene = 'SOURCE_SCENE_5' then 'SOURCE_SCENE_ADDITION_CONTACT'\n" +
            "when source_scene = 'SOURCE_SCENE_6' then 'SOURCE_SCENE_MANUALREVEIW_ADDITION_CONTACT'\n" +
            "when source_scene = 'SOURCE_SCENE_7' then 'SOURCE_SCENE_RECALL_CONTACT'\n" +
            "when source_scene = 'SOURCE_SCENE_8' then 'SOURCE_SCENE_CALLLOG_COLLECTION'\n" +
            "when source_scene = 'SOURCE_SCENE_9' then 'SOURCE_SCENE_PHONEBOOK_COLLECTION'\n" +
            "when source_scene = 'SOURCE_SCENE_10' then 'SOURCE_SCENE_CREDIT_CREDITREPORT'\n" +
            "when source_scene = 'SOURCE_SCENE_11' then 'SOURCE_SCENE_TRADE_CREDITREPORT'\n" +
            "when source_scene = 'SOURCE_SCENE_12' then 'SOURCE_SCENE_ADDRESS_CREATE'\n" +
            "when source_scene = 'SOURCE_SCENE_13' then 'SOURCE_SCENE_ADDRESS_MODIFY'\n" +
            "when source_scene = 'SOURCE_SCENE_14' then 'SOURCE_SCENE_API_COMPARE'\n" +
            "else source_scene\n" +
            "end as sourceScene,\n" +
            "source_system as sourceSystem, \n" +
            "use_relation as useRelation, \n" +
            "use_name as useName, \n" +
            "extend_info as extendInfo, \n" +
            "phone_type_latest as phoneTypeLatest, \n" +
            "created_at as createdAt, \n" +
            "updated_at as updatedAt\n" +
            "from ${tableName} where id  = ${id}"})
    MigrationContactCollection queryPersonasContactCollection(@Param("tableName") String tableName, @Param("id") Long id);

    /**
     * 获取客户地址解析结果信息
     *
     * @param tableName
     * @param id
     * @return
     */
    @Select({"select uid, \n" +
            "parse_type as parseType, \n" +
            "parse_value as parseValue,\n" +
            "province_name as provinceName, \n" +
            "province_code as provinceCode, \n" +
            "city_name as cityName, \n" +
            "city_code as cityCode, \n" +
            "district_name as districtName, \n" +
            "district_code as districtCode, \n" +
            "address as detailAddress, \n" +
            "is_deleted as isDeleted, \n" +
            "created_at as createdAt, \n" +
            "updated_at as updatedAt from ${tableName} where id  = ${id}"})
    MigrationAddressParseInfo queryPersonasUserAddressParseInfo(@Param("tableName") String tableName, @Param("id") Long id);

    /**
     * 根据uid查询用户hash数据
     *
     * @param uid
     * @return
     */
    @Select({"select uid, name, mobile, \n" +
            "certificate_no as certificateNo, \n" +
            "certificate_no_hash as certificateNoMd5, \n" +
            "mobile_hash as mobileMd5, \n" +
            "mobile_certificate_no_hash as mobileCertificateNoMd5, \n" +
            "certificate_no_mobile_hash as certificateNoMobileMd5, \n" +
            "name_mobile_hash as nameMobileMd5, \n" +
            "name_certificate_no_hash as nameCertificateNoMd5, \n" +
            "mobile_certificate_no_name_hash as mobileCertificateNoNameMd5, \n" +
            "certificate_no_sha256 as certificateNoSha256,\n" +
            "created_at as createdAt, \n" +
            "updated_at as updatedAt from user_hash where uid  = #{uid}"})
    MigrationHash queryPersonasUserHashByUid(@Param("uid") String uid);

    /**
     * 获取客户补件信息
     *
     * @param bizSerial
     * @return
     */
    @Select({"select \n" +
            "uid, type, \n" +
            "scene, \n" +
            "sec_scene as secScene, \n" +
            "tag, \n" +
            "supplement_info as supplementInfo, \n" +
            "biz_serial as bizSerial, \n" +
            "channel, \n" +
            "data_isolation_flag as dataIsolationFlag,\n" +
            "created_at as createdAt, updated_at as updatedAt\n" +
            "from user_supplement_info where biz_serial = #{bizSerial}"})
    List<MigrationSupplementInfo> queryPersonasSupplementInfo(@Param("bizSerial") String bizSerial);

    /**
     * 获取客户补件信息
     *
     * @param minId
     * @param maxId
     * @return
     */
    @Select({"select \n" +
            "uid, type, \n" +
            "scene, \n" +
            "sec_scene as secScene, \n" +
            "tag, \n" +
            "supplement_info as supplementInfo, \n" +
            "biz_serial as bizSerial, \n" +
            "channel, \n" +
            "data_isolation_flag as dataIsolationFlag,\n" +
            "created_at as createdAt, updated_at as updatedAt\n" +
            "from user_supplement_info where id between ${minId} and ${maxId}"})
    List<MigrationSupplementInfo> queryPersonasSupplementInfoList(@Param("minId") Long minId, @Param("maxId") Long maxId);
}
