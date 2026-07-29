package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.EncryptDecryptConfigMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

/**
 * @author wuxiaoxing
 * @date 2023/4/21 15:42
 */
public interface EncryptDecryptConfigWrapMapper extends EncryptDecryptConfigMapper {

    @Select({
            "select * from encrypt_decrypt_config",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `type` = #{type,jdbcType=VARCHAR} limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.EncryptDecryptConfigMapper.ResultMapWithBLOBs")
    EncryptDecryptConfigWithBLOBs queryByChannelAndType(@Param("channel") String channel, @Param("type") String type);
}
