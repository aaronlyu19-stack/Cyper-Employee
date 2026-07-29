package cn.caijiajia.fundcore.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * Created by huangshimin on 2022-06-09.
 */
public interface UltraOrderFixMapper {

    @Update({"update stage_order set stage_order_no = #{newStageOrderNo,jdbcType=VARCHAR}, hb_status = #{orderStatus,jdbcType=VARCHAR}, fund_status = #{orderStatus,jdbcType=VARCHAR} where stage_order_no = #{stageOrderNo,jdbcType=VARCHAR} and fund = #{fund,jdbcType=VARCHAR}"})
    int updateUltraStageOrder(@Param("newStageOrderNo") String newStageOrderNo, @Param("stageOrderNo") String stageOrderNo, @Param("fund") String fund, @Param("orderStatus") String orderStatus);

    @Update({"update trans_log set stage_order_no = #{newStageOrderNo,jdbcType=VARCHAR}, result = #{orderStatus,jdbcType=VARCHAR} where stage_order_no = #{stageOrderNo,jdbcType=VARCHAR} and bank = #{fund,jdbcType=VARCHAR}"})
    int updateUltraTransLog(@Param("newStageOrderNo") String newStageOrderNo, @Param("stageOrderNo") String stageOrderNo, @Param("fund") String fund, @Param("orderStatus") String orderStatus);

    @Update({"update bf_process_info set param = replace(param,#{stageOrderNo,jdbcType=VARCHAR},#{newStageOrderNo,jdbcType=VARCHAR}) where biz_serial = #{bizSerial,jdbcType=VARCHAR} and order_number= #{orderNumber,jdbcType=INTEGER}"})
    int replaceUltraOrderNoProcessInfo(@Param("newStageOrderNo") String newStageOrderNo, @Param("stageOrderNo") String stageOrderNo, @Param("bizSerial") String bizSerial, @Param("orderNumber") Integer orderNumber);

    @Update({"update bf_flow_info f inner join (select biz_serial,node,param,facts from bf_process_info where biz_serial = #{bizSerial,jdbcType=VARCHAR} and order_number= #{orderNumber,jdbcType=INTEGER}) p on p.biz_serial = f.biz_serial set f.node = p.node,f.request_param = p.param,f.facts = p.facts"})
    int updateUltraFlowInfo(@Param("bizSerial") String bizSerial, @Param("orderNumber") Integer orderNumber);


}
