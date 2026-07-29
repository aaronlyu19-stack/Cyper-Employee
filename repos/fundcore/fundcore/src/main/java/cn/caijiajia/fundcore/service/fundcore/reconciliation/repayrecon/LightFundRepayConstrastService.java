package cn.caijiajia.fundcore.service.fundcore.reconciliation.repayrecon;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.bo.StageOrder;
import cn.caijiajia.fundrecon.bo.StagePlan;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.fundrecon.service.database.IStagePlanAdapterService;
import cn.caijiajia.fundrecon.service.recon.verify.repay.contrast.IRepayConstrastService;
import cn.caijiajia.fundrecon.service.recon.verify.repay.contrast.impl.DefaultRepayConstrastService;
import cn.caijiajia.fundrecon.utils.DateStyle;
import cn.caijiajia.fundrecon.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class LightFundRepayConstrastService implements IRepayConstrastService {

    @Autowired
    private DefaultRepayConstrastService defaultRepayConstrastService;

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;
    @Autowired
    private IStagePlanAdapterService stagePlanAdapterService;
    @Autowired
    private ConfigurationService configurationService;

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts, RepayReconInfo repayReconInfo) {
        int repayAmt = repayReconInfo.getTotalAmount().intValue();
        // 查询还款计划
        StageOrder stageOrder = stageOrderAdapterService.getStageOrderLoanReceiptNo(repayReconInfo.getTransId());
        if (stageOrder == null){
            log.info("{},{},借据号在还呗不存在", DbKeyThreadlocalStore.getBankThreadLocal(), repayReconInfo.getTransId());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT);
            reconCounts.getBankLoanCount().getAndIncrement();
            reconCounts.getBankLoanAmt().getAndAdd(repayAmt);
            reconCounts.getHbLoanSingleOutCount().getAndIncrement();
            return true;
        }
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
        // 存储还款计划数据
        map.put(ReconConstants.STAGE_PLAN, stagePlan);
        reconCounts.getBankLoanCount().getAndIncrement();
        reconCounts.getBankLoanAmt().getAndAdd(repayAmt);
        reconCounts.getHbLoanCount().getAndIncrement();
        reconCounts.getHbLoanAmt().getAndAdd(stagePlan.getPrincipal()
                + stagePlan.getInterest()
                + (stagePlan.getDamageFee() == null ? 0 : stagePlan.getDamageFee()));

        // 更新还款计划状态
        StagePlan updStagePlan = new StagePlan();
        updStagePlan.setId(stagePlan.getId());
        updStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        updStagePlan.setFundRepaidTime(DateUtils.stringToDate(repayReconInfo.getTransDate(), DateStyle.YYYYMMDD));
        updStagePlan.setHbStatus(updStagePlan.getFundStatus());
        updStagePlan.setHbRepaidTime(updStagePlan.getFundRepaidTime());
        updStagePlan.setActualAmount(repayAmt);
        stagePlanAdapterService.updateByPrimaryKeySelective(updStagePlan);

        // 结清的时候更改订单表的资方状态和时间
        if (stageOrder.getTotalStage().equals(stagePlan.getStageNo())
                && StageOrderStatus.LENDING.name().equals(stageOrder.getFundStatus())) {
            StageOrder newOrder = new StageOrder();
            newOrder.setId(stageOrder.getId());
            newOrder.setFundStatus(StageOrderStatus.PAY_OFF.name());
            newOrder.setHbStatus(StageOrderStatus.PAY_OFF.name());
            newOrder.setFundRepayTime(DateUtils.stringToDate(repayReconInfo.getTransDate(), DateStyle.YYYYMMDD));
            stageOrderAdapterService.updateStageOrder(newOrder);
        }

        return false;
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        return defaultRepayConstrastService.compare(map, reconCounts);
    }

    @Override
    public List<StagePlan> getBankDroppedStagePlans(LocalDate reconDate) {
        return defaultRepayConstrastService.getBankDroppedStagePlans(reconDate);
    }

    @Override
    public boolean ableHandler(String bank) {
        FundsPartner fundsPartner = configurationService.getFundsPartner(bank);
        if (fundsPartner == null) {
            return false;
        }
        AssetAttributeEnum code = AssetAttributeEnum.getAssetAttributeEnumByCode(fundsPartner.getAssetsAttribute());
        if (AssetAttributeEnum.LIGNT_ASSET.equals(code)) {
            return true;
        }
        return false;
    }
}
