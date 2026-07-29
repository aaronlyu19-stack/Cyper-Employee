package cn.caijiajia.channelcore.components.service.repay;

import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.channelcore.req.RepayOrderInfo;
import cn.caijiajia.channelcore.req.RepayStagePlanInfo;
import cn.caijiajia.channelcore.req.RepaySubmitRequest;
import cn.caijiajia.channelcore.resp.RepayResultResponse;
import com.alibaba.fastjson.JSONObject;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款操作 bo vo 转换相关服务
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class RepayApplyBoConvert {

    /**
     * 请求参数转换成业务对象
     *
     * @param repaySubmitReq 还款提交请求参数
     * @return RepayApplyBo
     */
    @Mapping(target = "repayOrderInfoBoList", source = "repayOrderInfoList")
    @Mapping(target = "deductBillInfoBo", source = "deductBillInfo")
    @Mapping(target = "userCardInfoBo", source = "userCardInfoVo")
    public abstract RepayApplyBo req2RepayApplyBo(RepaySubmitRequest repaySubmitReq);

    /**
     * 请求参数转换成业务对象
     *
     * @param repaySubmitReq 还款提交请求参数
     * @return RepayApplyBo
     */
    @Mapping(target = "repayOrderInfoBoList", source = "repayOrderInfoList")
    @Mapping(target = "deductBillInfoBo", source = "deductBillInfo")
    @Mapping(target = "userCardInfoBo", source = "userCardInfoVo")
    @Mapping(target = "deductBillBOList", source = "deductBillList")
    @Mapping(target = "repaySync", constant = "Y")
    public abstract RepayApplyBo req2RepaySyncBo(RepaySubmitRequest repaySubmitReq);

    /**
     * 订单信息转换成业务对象
     *
     * @param repayOrderInfo 订单信息
     * @return RepayOrderInfoBo
     */
    @Mapping(target = "repayStagePlanInfoBoList", source = "repayStagePlanInfoList")
    public abstract RepayOrderInfoBo req2RepayOrderInfoBo(RepayOrderInfo repayOrderInfo);

    /**
     * 分期信息转换成业务对象
     *
     * @param repayStagePlanInfo 分期信息
     * @return RepayStagePlanInfoBo
     */
    public abstract RepayStagePlanInfoBo req2RepayStagePlanInfoBo(RepayStagePlanInfo repayStagePlanInfo);

    /**
     * 业务对象转换成响应对象
     *
     * @param repayApplyBo 业务对象
     * @return RepayResultResponse
     */
    @Mapping(target = "repayStatus", expression = "java(repayApplyBo.getRepayResultBo().getRepayOrderStatusEnum().name())")
    public abstract RepayResultResponse resp2RepayResultResponse(RepayApplyBo repayApplyBo);

    public List<RepayOrder> db2RepayOrderList(RepayApplyBo repayApplyBo, List<RepayOrderInfoBo> repayOrderInfoBoList) {
        return repayOrderInfoBoList.stream()
                .map(repayOrderInfoBo -> db2RepayOrder(repayApplyBo, repayOrderInfoBo))
                .collect(Collectors.toList());
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "serial", source = "repayApplyBo.bizSerial")
    @Mapping(target = "channel", source = "repayApplyBo.channel")
    @Mapping(target = "cuid", source = "repayApplyBo.openId")
    @Mapping(target = "orderNo", source = "repayOrderInfoBo.orderNo")
    @Mapping(target = "stages", expression = "java(db2Stages(repayOrderInfoBo.getRepayStagePlanInfoBoList()))")
    @Mapping(target = "repayType", source = "repayApplyBo.deductBillInfoBo.deductWayEnum")
    @Mapping(target = "status", expression = "java(cn.caijiajia.channelcore.enums.RepayOrderStatusEnum.CREATED.name())")
    @Mapping(target = "requestInfo", expression = "java(com.alibaba.fastjson.JSONObject.toJSONString(repayApplyBo))")
    public abstract RepayOrder db2RepayOrder(RepayApplyBo repayApplyBo, RepayOrderInfoBo repayOrderInfoBo);

    public String db2Stages(List<RepayStagePlanInfoBo> repayStagePlanInfoBoList) {
        List<String> stageList = repayStagePlanInfoBoList
                .stream()
                .map(repayStagePlanInfoBo -> String.valueOf(repayStagePlanInfoBo.getStageNo()))
                .collect(Collectors.toList());
        return JSONObject.toJSONString(stageList);
    }
}