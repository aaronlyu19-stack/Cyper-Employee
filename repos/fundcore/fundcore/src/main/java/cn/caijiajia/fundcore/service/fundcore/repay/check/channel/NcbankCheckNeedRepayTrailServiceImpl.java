package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 宁波通商银行检验是否需要试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.NCBANK, supportBanks = BankEnum.NCXWDBANK)
public class NcbankCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {

    @Autowired
    private CommonRepayCheckService commonRepayCheckService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        if (dataJson == null) {
            dataJson = new JSONObject();
        }
        //通过isIncomeNotify的还款，默认数禾扣款
        if (Objects.nonNull(dataJson.getBoolean("isIncomeNotify")) && dataJson.getBoolean("isIncomeNotify").equals(Boolean.TRUE)) {
            repayTransBo.setOnLineRepay(Boolean.FALSE);
            repayTransBo.getSparklingStrategyOutBo().getFundConfiguration().setNoCardNoContractNoIsSkip(true);
        } else {
            repayTransBo.setOnLineRepay(Boolean.TRUE);
        }
        String repayType = getRepayType(repayTransBo);
        //还款类型
        dataJson.put("repayType", repayType);
        dataJson.put("stageOrder", stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo()));
        repayTransBo.setDataJson(dataJson);
        //只有提前结清走试算
        log.info("宁波通商银行还款类型{}，{}", repayTransBo.getOrderNo(), dataJson.get("repayType"));
        if (Objects.equals(repayType, "ADVANCE")) {
            return true;
        }
        return false;
    }

    private String getRepayType(RepayTransBo repayTransBo) {
        if (commonRepayCheckService.isSettleAdvance(repayTransBo)) {
            repayTransBo.setSettle(true);
            return "ADVANCE";
        }
        return "ON_TIME";
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        if (dataJson == null) {
            dataJson = new JSONObject();
        }
        //通过isIncomeNotify的还款，默认数禾扣款
        if (Objects.nonNull(dataJson.getBoolean("isIncomeNotify")) && dataJson.getBoolean("isIncomeNotify").equals(Boolean.TRUE)) {
            repayTransBo.setOnLineRepay(Boolean.FALSE);
            repayTransBo.getSparklingStrategyOutBo().getFundConfiguration().setNoCardNoContractNoIsSkip(true);
        } else {
            repayTransBo.setOnLineRepay(Boolean.TRUE);
        }
        String repayType = getRepayType(repayTransBo);
        //还款类型
        dataJson.put("repayType", repayType);
        dataJson.put("stageOrder", stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo()));
        repayTransBo.setDataJson(dataJson);
    }
}
