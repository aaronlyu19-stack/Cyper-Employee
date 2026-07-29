package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@SupportBank(value = BankEnum.MSFUND,supportBanks = {BankEnum.ZSBANK})
public class FundStandOutRepayTrialService implements IRepayTrialService {
    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private CommonRepayTrialService commonRepayTrialService;

    @Autowired
    private IObtainDataService obtainDataService;

    /**
     * 通过资方接口试算提前结清的还款金额
     *
     * @param stageOrderNo 还呗订单号
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo){
        RepayTrialResp repayTrialResp = getRepayTrialInfo(stageOrderNo);
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        return null;
    }

    /**
     * 获取试算成分明细
     * @param stageOrderNo
     * @return
     */
    public RepayTrialResp getRepayTrialInfo(String stageOrderNo) {
            Map<String, Integer> resultMap = new HashMap<>();
            resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
            RepayTransBo repayTransBo = RepayTransBo.builder()
                    .bank(stageOrder.getFund())
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .orderNo(stageOrderNo)
                    .resultMap(resultMap)
                    .uid(stageOrder.getUid())
                    .build();
            JSONObject obtainData = obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo);
            if (repayTransBo.getDataJson() != null) {
                repayTransBo.getDataJson().putAll(obtainData);
            } else {
                repayTransBo.setDataJson(obtainData);
            }
            log.info("资金方还款试算入参bank=[{}],repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);
            RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
            log.info("资金方还款试算结果bank=[{}],repayTrialResp=[{}]", stageOrder.getFund(), JSON.toJSONString(repayTrialResp));
            return  repayTrialResp;
        }

    @Override
    public BankEnum getBank() {
        return BankEnum.MSFUND;
    }
}
