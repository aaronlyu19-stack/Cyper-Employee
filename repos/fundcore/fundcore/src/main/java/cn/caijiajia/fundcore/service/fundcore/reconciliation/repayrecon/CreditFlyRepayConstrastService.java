package cn.caijiajia.fundcore.service.fundcore.reconciliation.repayrecon;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.bo.StageOrder;
import cn.caijiajia.fundrecon.bo.StagePlan;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.fundrecon.service.database.IStagePlanAdapterService;
import cn.caijiajia.fundrecon.service.recon.verify.repay.contrast.IRepayConstrastService;
import cn.caijiajia.fundrecon.service.recon.verify.repay.contrast.impl.DefaultRepayConstrastService;
import cn.caijiajia.fundrecon.utils.DateStyle;
import cn.caijiajia.fundrecon.utils.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@SupportBankRecon(value = BankEnum.CREDITFLY,supportBanks = {BankEnum.SGFQ})
public class CreditFlyRepayConstrastService implements IRepayConstrastService {

    @Autowired
    private DefaultRepayConstrastService defaultRepayConstrastService;

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;
    @Autowired
    private IStagePlanAdapterService stagePlanAdapterService;

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts, RepayReconInfo repayReconInfo) {
        int repayAmt = repayReconInfo.getTotalAmount().intValue();
        // 查询还款计划
        StageOrder stageOrder = stageOrderAdapterService.getStageOrderLoanReceiptNo(repayReconInfo.getTransId());
        StagePlan stagePlan = stagePlanAdapterService.getStagePlan(stageOrder.getStageOrderNo(),
                Integer.parseInt(repayReconInfo.getStage()));
        // 还款计划不存在或还呗还款状态非结清
        if (stagePlan == null) {
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT);
            reconCounts.getBankLoanCount().getAndIncrement();
            reconCounts.getBankLoanAmt().getAndAdd(repayAmt);
            reconCounts.getHbLoanSingleOutCount().getAndIncrement();
            return true;
        }
        //如果本地资方是结清状态,不处理
        if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())){
            return false;
        }
        // 存储还款计划数据
        map.put(ReconConstants.STAGE_PLAN, stagePlan);
        reconCounts.getBankLoanCount().getAndIncrement();
        reconCounts.getBankLoanAmt().getAndAdd(repayAmt);
        reconCounts.getHbLoanCount().getAndIncrement();
        reconCounts.getHbLoanAmt().getAndAdd(stagePlan.getTotalAmount());

        // 更新还款计划
        StagePlan updStagePlan = new StagePlan();
        updStagePlan.setId(stagePlan.getId());
        updStagePlan.setActualAmount(repayAmt);
        stagePlanAdapterService.updateByPrimaryKeySelective(updStagePlan);

        return false;
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        RepayReconInfo repayReconInfo = getRepayReconInfo(map);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);

        // 如果对账状态不一致，记录状态差异
        boolean reconResult = repayReconInfo.getTransStatus().equals(convertRepayHbStatus(stagePlan))
                || (TransResultStatus.UNKNOWN.equals(convertRepayHbStatus(stagePlan)));
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.STATUS_DIF);
            JSONObject json = new JSONObject();
            json.put("hbStatus", stagePlan.getHbStatus());
            json.put("bankStatus", repayReconInfo.getTransStatus());
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        //如果对账金额不一致，记录金额差异
        int bankRepayAmt = repayReconInfo.getActualRepaidTotalAmount();
        reconResult = stagePlan.getActualAmount().equals(bankRepayAmt);
        if (!reconResult) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
            JSONObject json = new JSONObject();
            json.put("hbAmount", stagePlan.getActualAmount());
            json.put("bankAmount", bankRepayAmt);
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getLoanDifCount().getAndIncrement();
            return false;
        }

        // 对账状态及金额一致则成功
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        reconCounts.getLoanSuccessCount().getAndIncrement();
        return true;
    }

    /**
     * 解析还款详情
     *
     * @param map
     * @return
     */
    private RepayReconInfo getRepayReconInfo(Map<String, Object> map) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        return JSONObject.toJavaObject(object, RepayReconInfo.class);
    }

    /**
     * 转换订单的支付状态
     *
     * @param stagePlan
     * @return
     */
    protected TransResultStatus convertRepayHbStatus(StagePlan stagePlan) {
        String hbStatus = stagePlan.getHbStatus();

        if (StringUtils.isEmpty(hbStatus)) {
            return TransResultStatus.UNKNOWN;
        }

        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;
        switch (StagePlanStatusEnum.valueOf(hbStatus)) {
            case PAY_OFF:
                transResultStatus = TransResultStatus.SUCCESS;
                break;
            case FAIL:
                transResultStatus = TransResultStatus.FAILED;
                break;
            default:
        }

        return transResultStatus;
    }


    @Override
    public List<StagePlan> getBankDroppedStagePlans(LocalDate reconDate) {
        return defaultRepayConstrastService.getBankDroppedStagePlans(reconDate);
    }

    @Override
    public boolean ableHandler(String bank) {
//        FundsPartner fundsPartner = configurationService.getFundsPartner(bank);
//        if (fundsPartner == null) {
//            return false;
//        }
//        AssetAttributeEnum code = AssetAttributeEnum.getAssetAttributeEnumByCode(fundsPartner.getAssetsAttribute());
//        if (AssetAttributeEnum.LIGNT_ASSET.equals(code)) {
//            return true;
//        }
        return false;
    }
}
