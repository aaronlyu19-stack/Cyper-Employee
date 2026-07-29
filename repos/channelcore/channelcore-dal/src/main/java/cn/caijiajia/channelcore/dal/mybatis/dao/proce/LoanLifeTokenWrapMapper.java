package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.LoanLifeTokenMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LoanLifeToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

/**
 * 交易生命周期
 * @author wuxiaoxing
 * @date 2024/12/12 10:21
 */
@Mapper
public interface LoanLifeTokenWrapMapper extends LoanLifeTokenMapper {

    @Select("select * from loan_life_token where uid = #{uid} and channel = #{channel} and biz_code = #{bizCode} order by id desc limit 1")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LoanLifeTokenMapper.BaseResultMap")
    LoanLifeToken queryLastByUidChannelBizCode(@Param("uid") String uid, @Param("channel") String channel, @Param("bizCode") String bizCode);
}
