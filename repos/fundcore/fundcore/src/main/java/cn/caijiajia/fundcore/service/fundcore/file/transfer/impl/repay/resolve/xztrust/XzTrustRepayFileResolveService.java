package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.xztrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 西藏还款清单文件，文件包含正常还款，结清，代偿数据
 * Created by huangshimin on 2020-12-23.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XZTRUSTV2)
public class XzTrustRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private Configs configs;
    @Autowired
    private RepayPlanService repayPlanService;

    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        String bank = BankEnum.XZTRUSTV2.name();
        // 获取正常还款的分期计划
        List<RepayPlanItemBo> readRepayPlan = getNormalRepayPlanItemBos(bank, execDt);
        // 查询需要代偿的数据
        List<RepayPlanItemBo> marginPlans = getMarginPlans(bank, execDt);

        // 标记代偿订单
        Set<String> marginOrderNos = marginPlans.stream().map(RepayPlanItemBo::getStageOrderNo).collect(Collectors.toSet());

        // 构建代偿文件行
        List<StagePlan> contentList = marginPlans.stream().map(a -> {
            StagePlan stagePlan = new StagePlan();
            stagePlan.setStageOrderNo(marginOrder(a.getStageOrderNo()));
            stagePlan.setStageNo(a.getStageNo());
            return stagePlan;
        }).collect(Collectors.toList());
        // 构建正常还款文件行 排除代偿数据
        contentList.addAll(readRepayPlan.stream().filter(a -> !marginOrderNos.contains(a.getStageOrderNo())).map(a -> {
            StagePlan stagePlan = new StagePlan();
            stagePlan.setStageOrderNo(normalOrder(a.getStageOrderNo()));
            stagePlan.setStageNo(a.getStageNo());
            return stagePlan;
        }).collect(Collectors.toList()));


        return contentList;
    }



    /**
     * 获取正常还款的分期计划
     *
     * @param bank        资方
     * @param executeDate 业务日期
     * @return 分期计划
     */
    private List<RepayPlanItemBo> getNormalRepayPlanItemBos(String bank, Date executeDate) {
        boolean isReUpload = configs.getBankAssetidList().containsKey(CommonConstant.XZTRUSTV2_REPAY_FILE_REUPLOAD)
                && configs.getBankAssetidList().get(CommonConstant.XZTRUSTV2_REPAY_FILE_REUPLOAD).contains(bank);

        RepayPlanExample repayPlanExample = new RepayPlanExample();
        RepayPlanExample.Criteria criteria = repayPlanExample.createCriteria()
                .andFundStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                .andDebtTransferLabelEqualTo(DebtTransferLabelEnum.NONE.name())
                .andFundEqualTo(bank);

        if (isReUpload) {
            // 补传模式：只取当天还款时间，且actualLabel不为空
            criteria.andFundRepaidTimeBetween(new DateTime(executeDate).withTimeAtStartOfDay().toDate(),
                            new DateTime(executeDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                    .andActualLabelIsNotNull();
        } else {
            // 正常模式：取前3天到当天的还款时间，且actualLabel为空
            criteria.andFundRepaidTimeBetween(new DateTime(executeDate).withTimeAtStartOfDay().plusDays(-3).toDate(),
                            new DateTime(executeDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                    .andActualLabelIsNull();
        }

        List<RepayPlanItemBo> readRepayPlan = repayPlanService.listByExample(repayPlanExample);
        return Optional.ofNullable(readRepayPlan).orElse(new ArrayList<>());
    }


    private static String marginOrder(String orderNo) {
        return orderNo + ",margin";
    }

    private static String normalOrder(String orderNo) {
        return orderNo + ",normal";
    }

    /**
     * 获取符合代偿的分期计划
     *
     * @param bank   资方
     * @param execDt 业务日期
     * @return 分期计划
     */
    private List<RepayPlanItemBo> getMarginPlans(String bank, Date execDt) {

        Integer gracePeriod = configs.getFundcoreRepayGracePeriod().get(bank);
        // 通过资金配置中心获取，代偿/回购天数配置
        DateTime compensateEndDate = new DateTime(execDt)
                .withTimeAtStartOfDay().minusDays(gracePeriod);
        List<String> assetIds = configs.getBankAssetidList().get(CommonConstant.XZTRUSTV2_NEED_UPLOAD_COMPENSATION);

        List<RepayPlanItemBo> marginPlanList = new ArrayList<>();
        for (int i = 0; i <= configs.getMaxCompensateDay(); i++) {

            for (String assetId : assetIds) {
                Date repayDate = compensateEndDate.minusDays(i).toDate();
                // LENDING status condition
                RepayPlanExample repayPlanExampleByLending = new RepayPlanExample();
                repayPlanExampleByLending.createCriteria()
                        .andAgreedRepayDateEqualTo(repayDate)
                        .andFundEqualTo(bank)
                        .andHbStatusNotEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                        .andFundStatusEqualTo(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode())
                        .andDebtTransferLabelEqualTo(DebtTransferLabelEnum.NONE.name())
                        .andAssetIdEqualTo(assetId);

                Optional.ofNullable(repayPlanService.listByExample(repayPlanExampleByLending)).ifPresent(a -> marginPlanList.addAll(a));

                // PAY_OFF status condition
                RepayPlanExample repayPlanExampleByPayOff = new RepayPlanExample();
                repayPlanExampleByPayOff.createCriteria()
                        .andAgreedRepayDateEqualTo(repayDate)
                        .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                        .andHbRepaidTimeGreaterThanOrEqualTo(new DateTime(repayDate).plusDays(1).plusDays(gracePeriod).toDate())
                        .andActualLabelIsNull()
                        .andFundEqualTo(bank)
                        .andDebtTransferLabelEqualTo(DebtTransferLabelEnum.NONE.name())
                        .andAssetIdEqualTo(assetId);

                Optional.ofNullable(repayPlanService.listByExample(repayPlanExampleByPayOff)).ifPresent(a -> marginPlanList.addAll(a));
            }
        }
        return marginPlanList;
    }

}
