package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;

/**
 * 紫金还款个性化数据组装
 *
 * @author huchen
 * @date 2024/11/01
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZJRCBANK)
public class ZjrcBankCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {

    private static final String REPAY_MODE = "repayMode";

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private Configs configs;

    @Autowired
    private CommonRepayCheckService commonRepayCheckService;

    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        return true;
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        StagePlan minPlan = stagePlanService.getStagePlan(orderNo, Collections.min(repayTransBo.getStageNoList()));
        //获取到借款时候的transLog
        TransLog lendTransLog = transLogService.selectLendLogByOrderNo(orderNo, TransType.LEND.name());
        JSONObject dataJson = repayTransBo.getDataJson();
        //该笔订单的放款成功时间
        dataJson.put("zjrcLendDate", DateUtils.dateToString(lendTransLog.getMerchDate(), DateStyle.YYYY_MM_DD));
        //该笔还款首期的应还款日
        dataJson.put("repayDate", StagePlanStatusEnum.PAY_OFF.name().equals(minPlan.getHbStatus()) ?
                DateUtils.dateToString(minPlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD) : DateUtils.dateToString(minPlan.getRepayDate(), DateStyle.YYYY_MM_DD));
        if (repayTransBo.getSettle() != null && repayTransBo.getSettle()
                && StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus())
                && DateUtils.compareDate(new Date(), minPlan.getRepayDate()) <= 0) {
            List<Integer> integerList = repayTransBo.getStageNoList();
            if (integerList.size() == 1 && integerList.get(0).equals(order.getTotalStage()) && DateUtils.compareDate(new Date(), minPlan.getRepayDate()) == 0) {
                dataJson.put(REPAY_MODE, "00");
            } else {
                dataJson.put(REPAY_MODE, "02");
            }
        } else {
            boolean isRepayAdvance = commonRepayCheckService.isRepayAdvance(stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), Collections.min(repayTransBo.getStageNoList())));
            dataJson.put(REPAY_MODE, repayTransBo.getIsMargin() ? "03" : isRepayAdvance ? "01" : "00");
        }

    }
}
