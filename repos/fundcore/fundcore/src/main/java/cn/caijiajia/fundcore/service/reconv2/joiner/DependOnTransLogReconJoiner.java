package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.reconv2.checker.ReconChecker;
import cn.caijiajia.fundcore.util.NumericUtil;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.service.reconv2.helper.NumericHelper;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author yuboyang
 * @create 2022/10/31
 * @desc 没有期数的回购，还款对账 拼接器
 **/
@Slf4j
@Service
public class DependOnTransLogReconJoiner extends AbstractRepayReconJoiner {

    @Autowired
    private ReconChecker reconChecker;

    @Override
    public void process(RepayReconBo reconBo, StageOrder stageOrder, FundCoreRepayReconContext repayReconContext) {
        TransLog transLog = repayReconContext.getTransLog();
        if (transLog == null) {
            log.warn("金额项依赖TRANS_LOG,该对账行无法获取到对应的TransLog,{}", JSON.toJSONString(reconBo));
            throw new RuntimeException("金额项依赖TRANS_LOG,该对账行无法获取到对应的TransLog，请检查该对账行数据");
        }

        RepayResult repayResult = JSONObject.parseObject(transLog.getRespInfo(), RepayResult.class);
        Map<String, String> repayExts = repayResult.getRepayExts();
        reconBo.setActualRepaidPrincipal(NumericUtil.parseDecimal2Int(repayExts.get("PRINCIPAL")));
        reconBo.setActualRepaidInterest(NumericUtil.parseDecimal2Int(repayExts.get("FEE")));
        reconBo.setActualRepaidPenalty(NumericUtil.parseDecimal2Int(repayExts.get("INTEREST")));
        reconBo.setStageNo(transLog.getBeginStage());

    }

    @Override
    public boolean support(RepayReconBo reconBo, StageOrder stageOrder) {
        return reconChecker.dependTransLog(reconBo.getActualType());

    }

    @Override
    public int orderBy() {
        return Level.HIGH_LEVEL.getLevel();
    }

}
