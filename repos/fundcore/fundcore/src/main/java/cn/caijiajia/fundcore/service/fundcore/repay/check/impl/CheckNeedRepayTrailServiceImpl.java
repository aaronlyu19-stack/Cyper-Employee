package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.enums.RepayCheckEnum.ALL_SCENES_NEED_REPAY_TRIAL;

/**
 * 检验是否需要试算
 *
 * @author liuchenglong
 * @date 2022/01/19/6:55 下午
 */
@Service
public class CheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {

    @Autowired
    private CommonRepayCheckService commonRepayCheckService;

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayConfigs repayConfigs;

    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {

        // 针对债转前逾期的场景，走试算
        JSONObject ext = repayTransBo.getRepayReq().getExt() != null ? repayTransBo.getRepayReq().getExt() : new JSONObject();
        boolean needRepayTrial = ext.containsKey("overdueNeedRepayTrial") && ext.getBoolean("overdueNeedRepayTrial");
        if (needRepayTrial) {
            return true;
        }

        SparklingStrategyOutBo sparklingStrategyOutBo = repayTransBo.getSparklingStrategyOutBo();
        // 需要试算的场景
        List<String> repayTrialScenes = Optional.ofNullable(sparklingStrategyOutBo)
                .map(SparklingStrategyOutBo::getRepayTrialScenes).orElse(new ArrayList<>());
        // 方便测试环境配置
        if (!EnvUtil.isProd() && repayConfigs.getPreRepayCheckConfig().containsKey(repayTransBo.getBank())) {
            repayTrialScenes.addAll(repayConfigs.getPreRepayCheckConfig().get(repayTransBo.getBank()));
        }

        if (CollectionUtils.isEmpty(repayTrialScenes) || repayTrialScenes.contains(ALL_SCENES_NEED_REPAY_TRIAL.name())) {
            return true;
        }

        if (BankEnum.YQGFUND.name().equals(repayTransBo.getBank()) && (repayTrialScenes.contains(RepayCheckEnum.LAST_STAGE_REPAY_ADVANCE.name()) || repayTrialScenes.contains(RepayCheckEnum.OVERDUE.name()) || repayTrialScenes.contains(RepayCheckEnum.OVER_DUE_SETTLE.name()) || repayTrialScenes.contains(RepayCheckEnum.SETTLE_MIX_OVER_DUE.name()) || repayTrialScenes.contains(RepayCheckEnum.PART_STAGE_BY_DAY.name()))) {
            return true;
        }

        boolean repayTrial = false;
        // 针对还款日还款是否调用资方试算的配置
        if (CollectionUtils.isNotEmpty(repayTransBo.getStageNoList()) && repayTransBo.getStageNoList().size() == 1) {
            repayTrial = checkNeedRepayTrial(repayTransBo, repayTrialScenes);
        }

        return repayTrial ? repayTrial : commonRepayCheckService.isSettleAdvance(repayTransBo)
                && repayTrialScenes.contains(RepayCheckEnum.SETTLE_ADVANCE.name()) && !repayTrialScenes.contains(RepayCheckEnum.SETTLE_ADVANCE_NOT_NEED_TRIAL.name());
    }

    private boolean checkNeedRepayTrial(RepayTransBo repayTransBo, List<String> repayTrialScenes) {
        boolean repayTrial = false;
        Date now = new Date();
        StagePlan plan = stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), repayTransBo.getStageNoList().get(0));
        int compareValue = DateUtils.compareDate(plan.getHbRepaidTime() != null ? plan.getHbRepaidTime() : now, plan.getRepayDate());

        switch (compareValue) {
            case -1:// 当前时间或者客户还款时间在还款日之前，并且配置了提前还当期，走试算
                repayTrial = repayTrialScenes.contains(RepayCheckEnum.REPAY_ADVANCE.name());
                break;
            case 0:// 当前时间或者客户还款时间等于还款日，并且配置了还款日走试算
                repayTrial = repayTrialScenes.contains(RepayCheckEnum.ON_REPAY_DATE_NEED_REPAY_TRIAL.name());
                break;
            case 1:// 当前时间或者客户还款时间在还款日之后，并且配置了提前还当期，走试算
                repayTrial = repayTrialScenes.contains(RepayCheckEnum.IN_GRACE_NEED_REPAY_TRIAL.name());
                break;
            default:
        }
        // 灵活还款 和 逾期还款 都需要调用试算
        if (!repayTrial && repayTransBo.getRepaymentType() != null) {
            repayTrial = RepaymentTypeEnum.ANY_REPAY.name().equals(repayTransBo.getRepaymentType().name())
                    || RepaymentTypeEnum.EARLY_SETTLE.name().equals(repayTransBo.getRepaymentType().name());
        }

        return repayTrial;
    }


    @Override
    public void dataMarker(RepayTransBo repayTransBo) {

    }
}
