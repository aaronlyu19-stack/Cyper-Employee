package cn.caijiajia.fundcore.service.reconv2.repay.assembler;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
/**
 * @author MJC
 * @create 2021/12/13
 * @desc 本金容差 还款对账解析器
 **/
@Slf4j
@Service
public class OverToleranceAmtRepayPlanAssembler extends BaseRepayPlanAssembler {


    @Override
    public void assemble(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        log.info("标准化还款对账，资方存在本金差，容差处理,{}", reconBo.getBankRepayNo());
        super.assemble(context, reconBo);
    }

    @Override
    public boolean support(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = context.getOrigRepayPlanMap();
        RepayPlanItemBo repayPlanItemBo = repayPlanItemBoMap.get(reconBo.getStageNo());
        return reconChecker.overToleranceSupport(reconBo.getActualRepaidPrincipal(), repayPlanItemBo.getDuePrincipal());
    }

    @Override
    public int orderBy() {
        return Level.MIDDLE_LEVEL.getLevel();
    }
}
