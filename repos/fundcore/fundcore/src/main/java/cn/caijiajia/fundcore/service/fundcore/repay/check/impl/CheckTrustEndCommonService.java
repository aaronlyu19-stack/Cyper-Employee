package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2022/4/1 
 * @desc 检查信托是否结束
 **/
@Service
public class CheckTrustEndCommonService implements ICommonRepayCheckServiceV2 {

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private CommonConfigs commonConfigs;

    @Override
    public void checkRepay(String bank,List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        if (CollectionUtils.isEmpty(stagePlans)) {
            return;
        }
        if (!commonConfigs.getSupportTrustEndBanks().contains(bank)) {
            return;
        }
        StagePlan stagePlan = stagePlans.get(0);
        Date projectEndTime = fundConfigService.getProjectEndTime(stagePlan.getFund(), stagePlan.getAssetId());
        Date nowDate = new Date();
        if (projectEndTime != null && nowDate.compareTo(projectEndTime) > 0) {
            String msg = String.format("推送时间%s晚于信托结束时间%s!", DateUtils.dateToString(nowDate, DateStyle.YYYY_M_D_CN),DateUtils.dateToString(projectEndTime, DateStyle.YYYY_M_D_CN));
            throw new CjjClientException(ErrorResponse.PROJECT_ALREADY_END_ERROR_CODE, msg);
        }
    }
}
