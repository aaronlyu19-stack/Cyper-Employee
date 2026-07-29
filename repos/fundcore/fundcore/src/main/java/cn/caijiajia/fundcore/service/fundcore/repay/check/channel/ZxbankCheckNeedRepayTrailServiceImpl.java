package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 检验是否需要试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZXBANK,supportBanks = {BankEnum.ZXXWDBANK})
public class ZxbankCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {
    @Autowired
    private CommonRepayCheckService commonRepayCheckService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        dealRepayType(repayTransBo);
        return true;
    }

    private void dealRepayType(RepayTransBo repayTransBo) {
        Map<String, Integer> resultMap = repayTransBo.getResultMap();
        if (Objects.isNull(resultMap)) {
            resultMap = new HashMap<>(2);
        }
//        if (commonRepayCheckService.isSettleAdvance(repayTransBo)) {
//            resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.name(),1);
//        }
        List<RepayReq.StagePlanBo> stagePlans =  repayTransBo.getRepayReq().getStagePlans();
        RepayReq.StagePlanBo stagePlan = stagePlans.get(0);
        StagePlan queryStagePlan = stagePlanService.getStagePlan(stagePlan.getStageOrderNo(), stagePlan.getStage());
        Integer graceDay = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(repayTransBo.getRepayReq().getBank())).orElse(0);
        if (stagePlanService.isOverdueAfterGracePeriod(queryStagePlan, graceDay)) {
            resultMap.put(RepayCheckEnum.OVERDUE.name(),1);
        }
        repayTransBo.setResultMap(resultMap);
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {

    }
}
