package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.lanhaibank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.pipeline.v2.file.lanhaibank.LanHaiBankFileAnalysisProcess;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 还款文件，代偿确认，E002
 *
 * @Author wuhw
 * @Date 2022-05-04 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.LANHAIBANK)
public class LanHaiBankMarginGenerateService extends AbstractMarginFileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private Configs configs;

    private String cooprateId;

    private String marginAcct;

    private String marginOrg;

    private String guranteeAcct;

    private String guranteeOrg;
    @Override
    public String analysis(String bank, String evidence) {
        return null;
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo ,Map<String, Object> ext) {

        if (LanHaiBankFileAnalysisProcess.FILE_FIRST_FLAG.equals(orderPlusStageNo)) {
            // 文件首行
            return getFileFirstLine(ext.get("fileDate").toString());
        }

        if (LanHaiBankFileAnalysisProcess.FILE_END_FLAG.equals(orderPlusStageNo)) {
            // 文件尾行
            return getFileEndLine();
        }

        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }

        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 分期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan plan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (plan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        int damageFee = 0 ;
        //还款计划
        if(plan.getRepayDate().before(DateTime.now().minusDays(10).withTimeAtStartOfDay().toDate())){
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(plan.getStageOrderNo());
            if(stageOrder != null){
                try {
                    RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(stageOrder);
                    RepayPlanStoreResult.RepayPlan repayPlan  = repayPlanStoreResult.getPlans().stream()
                            .filter(stagePlan -> stagePlan.getStageNo().equals(stageNo)).findFirst().get();
                    damageFee = repayPlan.getDamageFee() ;
                }catch (Exception e){
                    log.warn("蓝海代偿-还款计划查询异常,{}",stageOrder.getStageOrderNo());
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        // 数据行
        sb.append("D").append("|");
        // 合作方标识 - 固定值
        sb.append(cooprateId).append("|");
        // 借据号
        sb.append(plan.getLoanReceiptNo()).append("|");
        // 代偿期次
        sb.append(plan.getStageNo()).append("|");
        // 总代偿金额
        sb.append(MoneyUtil.fen2Yuan(plan.getTotalAmount()).add(MoneyUtil.fen2Yuan(damageFee))).append("|");
        // 总代偿本金
        sb.append(MoneyUtil.fen2Yuan(plan.getPrincipal())).append("|");
        // 总代偿利息
        sb.append(MoneyUtil.fen2Yuan(plan.getInterest())).append("|");
        // 总代偿罚息和服务费
        sb.append(MoneyUtil.fen2Yuan(damageFee)).append("|");
        //应代偿日期，yyyymmdd
        sb.append("|");
        //实际代偿日期，yyyymmdd
        sb.append("|");
        Map<String, Object> map = configs.getBankProperties().get(plan.getAssetId());
        marginAcct = map.getOrDefault("marginAcct","").toString();
        marginOrg = map.getOrDefault("marginOrg","").toString();
        guranteeAcct = map.getOrDefault("guranteeAcct","").toString();
        guranteeOrg = map.getOrDefault("guranteeOrg","").toString();
        // 扣款卡号
        sb.append(marginAcct).append("|");
        // 扣款卡号归属行名称
        sb.append(marginOrg).append("|");
        sb.append("|");
        sb.append(guranteeAcct).append("|");
        sb.append(guranteeOrg);
        return sb.toString();

    }

    /**
     * 文件首行
     *
     * @return
     * @param fileDate
     */
    private String getFileFirstLine(String fileDate) {
        Map<String, Object> map = configs.getBankProperties().get("LANHAIBANK");
        cooprateId = map.getOrDefault("cooprateId","").toString();
        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder("H").append("|");
        // 流水号
        fileFirstLine.append(StringUtils.remove(UUID.randomUUID().toString(), "-")).append("|");
        // 合作方标识
        fileFirstLine.append(cooprateId).append("|");
        // 文件名
        fileFirstLine.append(StringUtils.join("001", "_", cooprateId, "_", fileDate, "_", "E002", ".txt")).append("|");
        // 文件类型
        fileFirstLine.append("E002").append("|");
        // 还款总笔数
        fileFirstLine.append(LanHaiBankFileAnalysisProcess.TOTAL_COUNT_FLAG).append("|");
        // 还款总金额
        fileFirstLine.append(LanHaiBankFileAnalysisProcess.TOTAL_AMOUNT_FLAG).append("|");
        // 请求执行日期,yyyymmdd
        fileFirstLine.append(fileDate).append("|");
        // 执行开始时间, yyyymmddHHMMSS
        fileFirstLine.append("|");
        // 执行结束时间，yyyymmddHHMMSS
        fileFirstLine.append("|");
        // 扩展字段
        fileFirstLine.append("|");
        return fileFirstLine.toString();
    }

    /**
     * 文件尾行
     *
     * @return
     */
    private String getFileEndLine() {

        // 文件尾行
        StringBuilder fileEndLine = new StringBuilder("F").append("|");
        // 还款总笔数
        fileEndLine.append(LanHaiBankFileAnalysisProcess.TOTAL_COUNT_FLAG);

        return fileEndLine.toString();
    }

}
