package cn.caijiajia.fundcore.service.fundcore.repay.message.defaults;

import cn.caijiajia.bankgateway.common.req.LabelOrderInfoReq;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractBuyBackHandleService;
import cn.caijiajia.standingbook.common.constants.assetlabel.AssetLabelEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Description: 文件回购默认实现
 * @Author: zhanghua
 * @CreateDate: 2020/6/4 10:46 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2020/6/4 10:46 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
public class DefaultBuyBackHandleService extends AbstractBuyBackHandleService {

    /**
     * 默认的回购处理逻辑，直接打标
     *
     * @param labelOrderInfoReq
     */
    @Override
    public void handleBuyBackByLabel(LabelOrderInfoReq labelOrderInfoReq) {
        List<LabelOrderInfoReq.LabelPlan> labelPlanList = labelOrderInfoReq.getLabelPlanList();
        List<TransLog> buyBackLog = new ArrayList<>(labelPlanList.size());
        List<JSONObject> buyBackRepayReconList = new ArrayList<>(labelPlanList.size());
        AtomicInteger seqNo = new AtomicInteger(0);
        for (LabelOrderInfoReq.LabelPlan labelPlan : labelPlanList) {
            if (AssetLabelEnum.BUYBACK.equals(labelPlan.getLabelType())) {
                buyBackLog.add(buildBuyBackTransLog(labelPlan, seqNo.getAndIncrement(), labelOrderInfoReq));
                updateBuyBackByLabel(labelPlan, buyBackRepayReconList);
            }
        }

        buyBackLog.forEach(transLogService::insertSelective);
        buyBackRepayReconList.forEach(json -> clearingRepayReconAgentAdapter.handleMargin(json, ClearingRepayLabelEnum.BUYBACK));
    }
}
