package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ZbankRepayReconService extends RepayReconService {

    @Override
    protected TransLogExample getTransLogExample(JSONObject object, StageOrder stageOrder) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andSerialNoEqualTo(object.getString("repayNo"))
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        return transLogExample;
    }

    @Override
    protected List<String> getRepaySubTransTypeList() {
        return Lists.newArrayList(BankEnum.ZBANK.name() + "_" + TranType.REPAY.toString(), BankEnum.ZBANK.name() + "_" + TranType.OFFLINE_REPAY.toString());
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        new SimpleDateFormat("yyyy-MM-dd");
        Date start = this.convertTime(orderDate, "start");
        this.convertTime(orderDate, "end");
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andMerchDateEqualTo(start).
                andResultEqualTo(TransResultStatus.SUCCESS.toString()).
                andTransTypeIn(this.getRepaySubTransTypeList()).
                andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
        List<TransLog> transLogList = this.transLogMapper.selectByExample(transLogExample);
        if (!CollectionUtils.isEmpty(transLogList)) {

            for (TransLog transLog : transLogList) {

                //众邦已经代偿的，用户还款时还款对账不记录
                if (transLog.getBeginStage().equals(transLog.getEndStage())) {
                    StagePlan plan = stagePlanService.getStagePlanByStage(transLog.getStageOrderNo(), transLog.getBeginStage());
                    Boolean isMargin = plan.getIsMargin();
                    if (isMargin != null && isMargin) {
                        continue;
                    }
                }

                reconCounts.getHbRepayCount().getAndIncrement();
                reconCounts.getHbRepayAmt().getAndAdd(transLog.getAmount());
                reconCounts.getBankRepaySingleOutCount().getAndIncrement();
                Map<String, Object> map = Maps.newHashMap();
                map.put(ReconConstants.TRANS_LOG_LIST, transLog);
                map.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
                map.put(ReconConstants.RECON_STATUS, ReconResultStatus.UNRECON.toString());
                map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
                this.saveDif2DB(map, orderDate);
            }
        }

    }


}
