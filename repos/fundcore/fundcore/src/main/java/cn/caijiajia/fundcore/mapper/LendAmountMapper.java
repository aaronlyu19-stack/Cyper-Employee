package cn.caijiajia.fundcore.mapper;

import cn.caijiajia.fundcore.bo.common.LendSuccessAmountBo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Created by heshuyuan on 18/10/15.
 */
public interface LendAmountMapper {
    List<LendSuccessAmountBo> getLendSuccessTotalAmount(String bank);


    @Select({"select sum(principal) " +
            " from `stage_plan` " +
            " where stage_order_no = #{orderNo,jdbcType=VARCHAR}"})
    Integer getPlanPrincipal(@Param("orderNo") String orderNo);
}
