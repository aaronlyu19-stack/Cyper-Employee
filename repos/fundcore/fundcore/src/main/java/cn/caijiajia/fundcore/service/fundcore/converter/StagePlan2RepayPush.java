package cn.caijiajia.fundcore.service.fundcore.converter;

import cn.caijiajia.fundcore.bo.common.RepayInfoPushBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Service;

@Service
public class StagePlan2RepayPush implements Converter<StagePlan,RepayInfoPushBo>{
    @Autowired
    private StageOrderService stageOrderService;
    @Override
    public RepayInfoPushBo convert(StagePlan source) {
        RepayInfoPushBo repayInfoPushBo=new RepayInfoPushBo();
        repayInfoPushBo.setAllRepay(false);
        repayInfoPushBo.setStagePlanList(Lists.newArrayList(source));
        repayInfoPushBo.setStageOrder(stageOrderService.getStageOrderByStageOrderNo(source.getStageOrderNo()));
        return repayInfoPushBo;
    }
}
