package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.model.ExtendInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * <pre>
 * 渠道扩展参数包装类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/23
 */
@Mapper
public interface ExtendInfoWrapMapper {

    /**
     * 批量保存渠道扩展信息
     *
     * @param tableName   渠道分区表
     * @param extendInfos 扩展信息列表
     */
    @Insert("<script>\n" +
            "  insert into \n" +
            "  ${tableName}\n" +
            "  (biz_serial, scene, ext_key, ext_value, del_flag, created_at, updated_at)\n" +
            "  values\n" +
            "  <foreach collection=\"extendInfos\" item=\"extendInfo\" index=\"index\" separator=\",\">\n" +
            "   (\n" +
            "    #{extendInfo.bizSerial,jdbcType=VARCHAR}, \n" +
            "    #{extendInfo.scene,jdbcType=VARCHAR}, \n" +
            "    #{extendInfo.extKey,jdbcType=VARCHAR}, \n" +
            "    #{extendInfo.extValue,jdbcType=VARCHAR}, \n" +
            "    true,\n" +
            "    now(), \n" +
            "    now()\n" +
            "    )\n" +
            "  </foreach>\n" +
            "</script>")
    void saveExtendInfos(@Param("tableName") String tableName, @Param("extendInfos") List<ExtendInfo> extendInfos);

    /**
     * 逻辑删除扩展信息
     *
     * @param tableName 渠道分区表
     * @param bizSerial 业务流水号
     * @param scene     场景
     */
    @Update("update ${tableName} set del_flag = false \n" +
            "where biz_serial = #{bizSerial,jdbcType=VARCHAR} and scene = #{scene,jdbcType=VARCHAR}")
    void deleteExtendInfos(@Param("tableName") String tableName, @Param("bizSerial") String bizSerial, @Param("scene") String scene);

    /**
     * 根据业务流水号和场景查询扩展列表
     *
     * @param tableName 渠道分区表
     * @param bizSerial 业务流水号
     * @param scene     场景
     * @return 扩展信息列表
     */
    @Select({
            "select * from ${tableName}",
            "where `biz_serial` = #{bizSerial,jdbcType=VARCHAR} and `scene` = #{scene,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.proce.ExtendInfoWrapMapper.BaseResultMap")
    List<ExtendInfo> queryExtendInfo(@Param("tableName") String tableName, @Param("bizSerial") String bizSerial, @Param("scene") String scene);
}
