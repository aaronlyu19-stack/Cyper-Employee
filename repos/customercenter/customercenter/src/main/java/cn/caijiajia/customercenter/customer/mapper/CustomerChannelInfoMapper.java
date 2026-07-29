package cn.caijiajia.customercenter.customer.mapper;


import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 渠道表的数据表操作mapper，原则上不允许在service里裸用mapper
 *
 * @author 林选伟
 * @date 2024/4/23 12:01
 */
public interface CustomerChannelInfoMapper extends BaseMapper<CustomerChannelInfo> {

    /**
     * 更新客户渠道收入上下限
     *
     * @param uid 用户ID
     * @param incomeLowerLimit 收入下限
     * @param incomeUpperLimit 收入上限
     */
    @Update("update customer_channel_info set income_lower_limit = #{incomeLowerLimit}, income_upper_limit = #{incomeUpperLimit} where uid = #{uid}")
    void updateIncomeRange(@Param("uid") String uid,
                          @Param("incomeLowerLimit") Integer incomeLowerLimit,
                          @Param("incomeUpperLimit") Integer incomeUpperLimit);
}
