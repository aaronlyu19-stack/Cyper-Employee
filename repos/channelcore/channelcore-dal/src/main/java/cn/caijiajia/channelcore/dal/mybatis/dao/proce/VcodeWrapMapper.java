package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.VcodeMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import org.apache.ibatis.annotations.*;

@Mapper
public interface VcodeWrapMapper extends VcodeMapper {
    @Select({
            "select * from `bus_vcode`",
            "where `mobile` = #{mobile,jdbcType=VARCHAR} and `identifier` = #{identifier,jdbcType=VARCHAR} order by created_at desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.VcodeMapper.BaseResultMap")
    Vcode selectByMobile(@Param("mobile") String mobile, @Param("identifier") String identifier);

    @Select({
            "select * from bus_vcode where mobile = #{mobile,jdbcType=VARCHAR} and identifier = #{identifier,jdbcType=VARCHAR} "
                    + " and channel = #{channel,jdbcType=VARCHAR} order by created_at desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.VcodeMapper.BaseResultMap")
    Vcode findOneByMobilAndIdNoAndChannelOrdCreat(@Param("mobile") String mobile, @Param("identifier") String identifier,
                                                  @Param("channel") String channel);

    @Select({
            "select * from bus_vcode where seq_no = #{seqNo,jdbcType=VARCHAR} and identifier = #{identifier,jdbcType=VARCHAR} "
                    + " and channel = #{channel,jdbcType=VARCHAR} order by created_at desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.VcodeMapper.BaseResultMap")
    Vcode findOneBySeqAndIdenAndChannOrdCreat(@Param("seqNo") String seqNo, @Param("identifier") String identifier,
                                              @Param("channel") String channel);

    @Update(
            "update bus_vcode set check_pass = #{checkPass,jdbcType=BIT} where id = #{id,jdbcType=INTEGER} "
    )
    int updateCheckPassById(@Param("id") Integer id, @Param("checkPass") Boolean checkPass);

    @Select({
            "select * from bus_vcode where seq_no = #{seqNo,jdbcType=VARCHAR} order by created_at desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.VcodeMapper.BaseResultMap")
    Vcode findOneBySeqNo(@Param("seqNo") String seqNo);
}