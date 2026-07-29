package cn.caijiajia.fundcore.service.fundcore.converter;

import cn.caijiajia.fundcore.bo.common.RepayInfoPushBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import com.google.common.collect.Lists;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Service;

@Service
public class StageOrder2RepayPush implements Converter<StageOrder,RepayInfoPushBo>{
    @Override
    public RepayInfoPushBo convert(StageOrder source) {
        RepayInfoPushBo repayInfoPushBo=new RepayInfoPushBo();
        repayInfoPushBo.setStageOrder(source);
        repayInfoPushBo.setStagePlanList(Lists.newArrayList());
        repayInfoPushBo.setAllRepay(true);
        return repayInfoPushBo;
    }
}
