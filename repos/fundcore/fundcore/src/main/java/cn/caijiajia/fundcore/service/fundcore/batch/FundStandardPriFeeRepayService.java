package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Created by huangshimin on 2022-10-14.
 */
@Slf4j
@Service
public class FundStandardPriFeeRepayService extends LimitQueryService {


    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    private FundStandardRepayPushService fundStandardRepayPushService;

    @Autowired
    protected TransLogService transLogService;
    @Autowired
    private RepayPlanService repayPlanService;

    @Override
    public Integer getCount(Date date) {
        return stagePlanService.countByExample(createStagePlanExample(date));
    }

    public void execute(Date date) {
        //execute0(date);
        //不分页处理  数据量级比较小, 分页导致索引失效,慢查耗费十来分钟
        // where `repay_date` = '2025-04-22' and `fund_status` = 'LENDING' and `hb_pre_status` in ('PRINCIPAL_INTEREST_ADVANCE', 'REPAY_ADVANCE') and `fund` = 'XYXJ'
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
        log.info("FundStandardPriFeeRepayService创建hold账入账推送业务流, 不分页  stagePlan counts:{}", stagePlans.size());
        for (StagePlan stagePlan : stagePlans) {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stagePlan.getStageOrderNo());
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoRangeAndTransType(stagePlan.getStageOrderNo(), stagePlan.getStageNo(), TransType.INCOME.name());
            if (transLog != null && !TransResultStatus.FAILED.name().equals(transLog.getResult())) {
                continue;
            }
            log.info("FundStandardPriFeeRepayService,不分页,创建hold账入账推送业务流,{},{}", stageOrder.getLoanReceiptNo(), stageOrder.getStageOrderNo());
            fundStandardRepayPushService.pushPriFeeRepay(stagePlan, stageOrder);
        }
    }


    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
        for (StagePlan stagePlan : stagePlans) {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stagePlan.getStageOrderNo());
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoRangeAndTransType(stagePlan.getStageOrderNo(), stagePlan.getStageNo(), TransType.INCOME.name());
            if (transLog != null && !TransResultStatus.FAILED.name().equals(transLog.getResult())) {
                continue;
            }
            log.info("FundStandardPriFeeRepayService,创建hold账入账推送业务流,{},{}", stageOrder.getLoanReceiptNo(), stageOrder.getStageOrderNo());
            fundStandardRepayPushService.pushPriFeeRepay(stagePlan, stageOrder);
        }


    }

    @Override
    public Integer limit() {
        return 500;
    }

    /**
     * 本息结清hold账, 提前结清hold账的标志
     * @param date
     * @return
     */
    private StagePlanExample createStagePlanExample(Date date) {
        Date realDate = new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(realDate)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andHbPreStatusIn(Lists.newArrayList(RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE.name(), RepayCheckEnum.REPAY_ADVANCE.name()))
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

}
