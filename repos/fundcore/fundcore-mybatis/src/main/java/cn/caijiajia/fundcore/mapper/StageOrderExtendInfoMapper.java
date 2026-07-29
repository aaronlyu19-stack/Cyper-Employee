package cn.caijiajia.fundcore.mapper;

import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

public interface StageOrderExtendInfoMapper {
//    保存协议订单相关信息
    void insertStageOrderExtendInfo(@Param("paramsMap")Map paramsMap,@Param("stageOrderExtendInfo") StageOrderExtendInfo stageOrderExtendInfo);
//    更新协议订单相关信息
    void updateStageOrderExtendInfo(@Param("paramsMap")Map paramsMap,@Param("stageOrderExtendInfo") StageOrderExtendInfo stageOrderExtendInfo);
//    查询协议订单相关信息
    int selectStageOrderExtendInfo(String orderNo);
//    查询协议lpr相关信息
    StageOrderExtendInfo getLprStageOrderExtendInfo(String orderNo);

    //    查询协议lpr相关信息
    StageOrderExtendInfo getByOrderNo(String orderNo);
}
