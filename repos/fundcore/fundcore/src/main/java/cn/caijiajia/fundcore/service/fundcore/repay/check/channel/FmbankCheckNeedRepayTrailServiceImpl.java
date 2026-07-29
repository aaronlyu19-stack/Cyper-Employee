package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 检验是否需要试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.FMBANK,supportBanks ={BankEnum.FMXWDBANK})
public class FmbankCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {
    @Autowired
    private CommonRepayCheckService commonRepayCheckService;
    @Autowired
    private StagePlanService stagePlanService;


    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        SparklingStrategyOutBo sparklingStrategyOutBo = repayTransBo.getSparklingStrategyOutBo();
        JSONObject dataJson = new JSONObject();
        dataJson.put("repayType", getRepayType(repayTransBo));
        repayTransBo.setDataJson(dataJson);
        // 需要试算的场景
        List<String> repayTrialScenes = Optional.ofNullable(sparklingStrategyOutBo)
                .map(SparklingStrategyOutBo::getRepayTrialScenes).orElse(null);
        if (CollectionUtils.isEmpty(repayTrialScenes) || AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId())) {
            return true;
        }
        return commonRepayCheckService.isSettleAdvance(repayTransBo)
                && repayTrialScenes.contains(RepayCheckEnum.SETTLE_ADVANCE.name());
    }

    private String getRepayType(RepayTransBo repayTransBo) {
        //兼容灵活还款
        if (isSettle(repayTransBo)) {
            return "ADVANCE";
        }
        if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId())) {
            if (isAnyRepay(repayTransBo)) {
                return "PAY_DOWN";
            }
        }
        if (isOverdue(repayTransBo)) {
            return "OVERDUE";
        }
        return "ON_TIME";
    }

    public boolean isAnyRepay(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        StagePlan stagePlan = stagePlanService.getStagePlan(repayReq.getOrderNo(), Collections.min(repayTransBo.getStageNoList()));
        if (!isSettle(repayTransBo) && DateUtils.compareDate(stagePlan.getRepayDate(), new Date()) > 0) {
            return true;
        }
        return false;
    }

    public boolean isSettle(RepayTransBo repayTransBo) {
        if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId())) {
            RepayReq repayReq = repayTransBo.getRepayReq();
            Boolean settle = Optional.of(repayReq.getExt()).map(map -> map.getBoolean("settle")).orElse(false);
            return settle;
        }
        return commonRepayCheckService.isSettleAdvance(repayTransBo);
    }

    public boolean isOverdue(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        StagePlan stagePlan = stagePlanService.getStagePlan(repayReq.getOrderNo(), Collections.min(repayTransBo.getStageNoList()));
        if (stagePlanService.isOverdue(stagePlan)) {
            return true;
        }
        return false;
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {
        JSONObject dataJson = new JSONObject();
        dataJson.put("repayType", getRepayType(repayTransBo));
        repayTransBo.setDataJson(dataJson);
    }
}
