package cn.caijiajia.channelcore.components.service.repay;

import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.service.notify.NotifyConverter;
import cn.caijiajia.channelcore.req.RepayResultQueryRequest;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.resp.LendResultResponse;
import cn.caijiajia.channelcore.resp.RepayIncomeResp;
import cn.caijiajia.channelcore.resp.RepayResultResponse;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款操作 bo vo 转换相关服务
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class RepayResultBoConvert {
    @Autowired
    private NotifyConverter notifyConverter;

    public abstract RepayResultBo req2RepayResultBo(RepayResultQueryRequest repayResultQueryRequest);

    @Mapping(target = "repayStatus", expression = "java(repayResultBo.getRepayOrderStatusEnum().name())")
    public abstract RepayResultResponse resp2RepayResultResponse(RepayResultBo repayResultBo);

    public abstract RepayIncomeResp resp2RepayIncomeResultResponse(RepayResultBo repayResultBo);

    @Mapping(target = "repayOrderNoList", expression = "java(bo2RepayOrderNoList(repayApplyBo.getRepayOrderInfoBoList()))")
    public abstract RepayResultBo bo2RepayResultBo(RepayApplyBo repayApplyBo);

    public List<String> bo2RepayOrderNoList(List<RepayOrderInfoBo> repayOrderInfoBoList) {
        return repayOrderInfoBoList.stream().map(RepayOrderInfoBo::getOrderNo).collect(Collectors.toList());
    }

    public ChannelResp convertNotify(RepayApplyBo repayApplyBo) {
        RepayResultResponse repayResultResponse = resp2RepayResultResponse(repayApplyBo.getRepayResultBo());
        return notifyConverter.buildChannelResp(repayResultResponse);
    }
}