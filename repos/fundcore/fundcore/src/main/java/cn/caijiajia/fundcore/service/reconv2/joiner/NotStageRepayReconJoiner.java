package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.ReconRepayType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author MJC
 * @create 2022/9/2
 * @desc 没有期数的，还款对账 拼接器
 **/
@Slf4j
@Service
public class NotStageRepayReconJoiner extends AbstractRepayReconJoiner {


    @Override
    public void process(RepayReconBo reconBo, StageOrder stageOrder, FundCoreRepayReconContext repayReconContext) {
        TransLog transLog = getTransLog(reconBo, stageOrder,repayReconContext);
        reconBo.setStageNo(transLog.getBeginStage());
    }

    private TransLog getTransLog(RepayReconBo reconBo, StageOrder stageOrder,FundCoreRepayReconContext repayReconContext) {
        TransLog transLog = repayReconContext.getTransLog();
        if (transLog == null && ReconRepayType.S.name().equals(reconBo.getRepayType())) {
            String stageOrderNo = stageOrder.getStageOrderNo();
            TransLogExample example = new TransLogExample();
            example.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                    .andBankEqualTo(stageOrder.getFund()).andTransTypeEqualTo(TransType.INCOME.toString())
                    .andEndStageEqualTo(stageOrder.getTotalStage());
            List<TransLog> transLogs = transLogService.selectTransLogs(example);
            if(CollectionUtils.isNotEmpty(transLogs)){
                return transLogs.get(0);
            }
        }
        if(transLog == null){
            transLog = transLogService.selectTransLogByParentSerialAndStageOrderNo(reconBo.getBankRepayNo(),stageOrder.getStageOrderNo());
        }
        if (transLog == null) {
            transLog = transLogService.selectTransLogByBizSerial(reconBo.getBankRepayNo());
        }
        if (transLog == null) {
            log.warn("该对账行无法获取对应期数,{}", JSON.toJSONString(reconBo));
            throw new RuntimeException("该对账行无法获取对应期数，请检查该对账行数据");
        }
        repayReconContext.setTransLog(transLog);
        return transLog;
    }

    @Override
    public boolean support(RepayReconBo reconBo, StageOrder stageOrder) {
        return notStageNo(reconBo, stageOrder);
    }
}
