package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class XishangRepayReconService extends RepayResultReconService {

    @Autowired
    private TransLogService transLogService;

    @Override
    public void updateReconStatus(Map<String, Object> map) {
        // 如果订单不存在则不更新
        if (map.get(ReconConstants.STAGE_PLAN) == null) {
            return;
        }
        JSONObject bankDate = (JSONObject) map.get(ReconConstants.BANK_DATA);

        if (bankDate == null){
            StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
            // 更新还款记录对账状态为成功
            StagePlan updTransLog = new StagePlan();
            updTransLog.setId(stagePlan.getId());
            updTransLog.setReconState(map.get(ReconConstants.RECON_STATUS).toString());
            stagePlanService.updateByPrimaryKeySelective(updTransLog);
            return;
        }

        RepayReconInfo reconInfo = JSONObject.parseObject(bankDate.toJSONString(), RepayReconInfo.class);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);

        // 更新还款记录对账状态为成功
        StagePlan updTransLog = new StagePlan();
        updTransLog.setId(stagePlan.getId());
        updTransLog.setFee(reconInfo.getActualRepaidPenalty());
        //线下还款不用单独落分账信息
        //INCOME类型的translog为空，代表线上还款，此时会落分账信息，否则为线下还款，不需要落分账信息
        TransLogExample example = new TransLogExample();
        example.createCriteria().andTransTypeEqualTo("INCOME")
                .andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andBeginStageGreaterThanOrEqualTo(stagePlan.getStageNo())
                .andEndStageLessThanOrEqualTo(stagePlan.getStageNo());
        List<TransLog> transLogs = transLogService.selectTransLogs(example);
        if (CollectionUtils.isEmpty(transLogs)){
            JSONObject jsonObject = new JSONObject();
            //担保费
            jsonObject.put("shuheAmount", reconInfo.getActualRepaidCharge());
            //本金+利息+罚息
            jsonObject.put("bankAmount", reconInfo.getTotalAmount());
            updTransLog.setExtraParam(JSON.toJSONString(jsonObject));
        }
        updTransLog.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        updTransLog.setReconState(map.get(ReconConstants.RECON_STATUS).toString());
        stagePlanService.updateByPrimaryKeySelective(updTransLog);
    }
}
