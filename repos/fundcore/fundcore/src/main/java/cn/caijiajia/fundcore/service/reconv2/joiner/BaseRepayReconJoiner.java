package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaseRepayReconJoiner extends AbstractRepayReconJoiner{


    @Override
    public void process(RepayReconBo reconBo, StageOrder stageOrder, FundCoreRepayReconContext repayReconContext) {

    }

    @Override
    public boolean support(RepayReconBo reconBo, StageOrder stageOrder) {
        return false;
    }
}
