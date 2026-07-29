package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.BindCardBkMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCardBk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BindCardBkWrapMapper extends BindCardBkMapper {
    @Select({
            "select * from `bus_bind_card_bk`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `bank_card_no` = #{bankCardNo,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardBkMapper.BaseResultMap")
    BindCardBk queryByCuidAndChannelAndCardNo(@Param("cuid") String cuid, @Param("channel") String channel, @Param("bankCardNo") String bankCardNo);

}