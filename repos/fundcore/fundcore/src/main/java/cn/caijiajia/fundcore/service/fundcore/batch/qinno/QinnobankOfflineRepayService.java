package cn.caijiajia.fundcore.service.fundcore.batch.qinno;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.batch.zbank.ZbankOfflineRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xishbank.XishbankRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Objects;

/**
 * 锡商银行线下还款推送资方
 *
 * @author 胡彪
 * @date 2020-07-08
 */
@Slf4j
@Service
public class QinnobankOfflineRepayService extends ZbankOfflineRepayService {

    @Autowired
    private XishbankRepaySuccessService xishbankRepaySuccessService;

    @Override
    public void newPipelineTask(StagePlan stagePlan) {
        if (Objects.equals(stagePlan.getHbPreStatus(), RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE.name())
                || Objects.equals(stagePlan.getHbPreStatus(), RepayCheckEnum.REPAY_ADVANCE.name())) {
            log.info("QinnobankOfflineRepayService, 提前还款打标分期使用标准流程推送，本次Job不做推送,stagePlan:{}",
                    JSON.toJSONString(stagePlan));
            return;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
        repaySuccessInfo.setUid(stageOrder.getUid());
        repaySuccessInfo.setStageList(Collections.singletonList(stagePlan.getStageNo()));
        repaySuccessInfo.setBank(BankEnum.QINNOBANK);
        xishbankRepaySuccessService.doAfterStagePlanPayOff(repaySuccessInfo);
    }
}
