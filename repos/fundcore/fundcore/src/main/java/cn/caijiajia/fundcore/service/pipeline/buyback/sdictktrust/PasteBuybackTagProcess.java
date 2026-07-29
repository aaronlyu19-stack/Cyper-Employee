package cn.caijiajia.fundcore.service.pipeline.buyback.sdictktrust;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.BuybackBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.RepaySparklingRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.standingbook.common.constants.assetlabel.AssetLabelEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PasteBuybackTagProcess extends AutoNameProcess<BuybackBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    protected S3Service s3Service;

    @Autowired
    private ClearingRepayService clearingRepayService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private RepaySparklingRepayPlanService repaySparklingRepayPlanService;

    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Override
    protected ProcessResult doProcess(ProcessContext<BuybackBo> context, BuybackBo buybackBo) {

        if (StatusEnum.SUCCESS.equals(buybackBo.getBuybackResult().getStatus())) {
            if (buybackBo.getParams() != null && StringUtils.isNotBlank(buybackBo.getParams().getString(CommonConstant.READ_FILE)) && "true".equals(buybackBo.getParams().getString(CommonConstant.READ_FILE))) {
                if (!s3Service.doesObjectExist(buybackBo.getParams().getString("bucketName"), buybackBo.getParams().getString("filePath"))) {
                    log.warn("回购文件不存在:{}", buybackBo.getParams().getString("filePath"));
                    return createPausedProcessResult("回购文件不存在");
                }
                DbKeyThreadlocalStore.setBankThreadLocal(buybackBo.getBank());
                pasteTag(analysisBuybackFile(buybackBo.getParams().getString("bucketName"), buybackBo.getParams().getString("filePath")), true);
            } else {
                List<TransLog> transLogListByBatchNo = transLogService.getTransLogListByBatchNo(buybackBo.getBatchNo(), AssetLabelEnum.BUYBACK.name());
                if (!CollectionUtils.isEmpty(transLogListByBatchNo)) {
                    List<JSONObject> buyBackRepayReconList = new ArrayList<>(transLogListByBatchNo.size());
                    for (TransLog bugBackList : transLogListByBatchNo) {
                        updateBuyBackPlan(bugBackList, buyBackRepayReconList);
                    }
                    buyBackRepayReconList.forEach(json -> clearingRepayReconAgentAdapter.handleMargin(json, ClearingRepayLabelEnum.BUYBACK));
                }
            }

        }

        return createSuccessProcessResult();
    }

    private void updateBuyBackPlan(TransLog log,
                                   List<JSONObject> buyBackRepayReconList) {
        StagePlan stagePlan = stagePlanService.getStagePlanByStage(log.getStageOrderNo(), log.getBeginStage());


        StagePlan sp = new StagePlan();
        sp.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        sp.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
        sp.setFundRepaidTime(log.getMerchDate());
        sp.setIsMargin(true);
        sp.setActualAmount(log.getAmount());

        stagePlanService.updatePlanByOrderNoAndStageNo(sp, log.getStageOrderNo(), log.getBeginStage());

        buyBackRepayReconList.add(clearRepayReconPlan(log, stagePlan));

        if (stagePlan.getTotalStage().equals(log.getBeginStage())) {
            StageOrder stageOrder = new StageOrder();
            stageOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            stageOrder.setFundRepayTime(DateTime.now().toDate());
            stageOrderService.updateOrderByOrderNo(stageOrder, stagePlan.getStageOrderNo());
        }

    }

    /**
     * 实标
     *
     * @param log
     * @param stagePlan
     * @return
     */
    protected JSONObject clearRepayReconPlan(TransLog log, StagePlan stagePlan) {

        JSONObject marginFile = new JSONObject();
        marginFile.put(MarginReconConstant.STAGE_NO, stagePlan.getStageNo());
        marginFile.put(MarginReconConstant.MARGIN_DATE, DateUtils.dateToString(log.getMerchDate(), DateStyle.YYYYMMDD));
        marginFile.put(MarginReconConstant.LOAN_NO, stagePlan.getLoanReceiptNo());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, log.getAmount() == 0 ? 0 : stagePlan.getPrincipal());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, log.getAmount() == 0 ? 0 : log.getAmount() - stagePlan.getPrincipal());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, 0);
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_FEE, 0);

        return marginFile;

    }

    /**
     * 解析国投回购文件，跳过第一行，第一行是汇总信息
     *
     * @param bucketName
     * @param filePath
     * @return
     */
    private List<String> analysisBuybackFile(String bucketName, String filePath) {
        try (InputStream in = s3Service.downloadFile(bucketName, filePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            List<String> content = new ArrayList<>();
            reader.readLine();//跳过第一行
            String line;
            while ((line = reader.readLine()) != null) {
                content.add(line);
            }
//            log.info("文件中的内容{}", JSON.toJSONString(content));
            return content;
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
        }
    }

    private void pasteTag(List<String> stageOrderList, boolean isOssFile) {
        int realExecute = 0;
        Set<String> stageOrderNos = Sets.newHashSet();
        for (String stageOrder : stageOrderList) {

            try {
                // 解析stageOrder  字符串格式"stageOrderNo|stagePlanNo|actualAmount"
                List<String> stageOrderObj = Splitter.on("|").splitToList(stageOrder);
                String stageOrderNo;
                String stagePlanNo = "";
                String actualAmount;
                Date buyBackDate;
                String stageNo = "";
                if (!isOssFile) {
                    stageOrderNo = stageOrderObj.get(0);
                    stagePlanNo = stageOrderObj.get(1);
                    actualAmount = stageOrderObj.get(2);
                    buyBackDate = DateTime.now().toDate();
                } else {
                    stageOrderNo = stageOrderObj.get(0);
                    stageNo = stageOrderObj.get(1);
                    buyBackDate = DateUtils.parseDate(stageOrderObj.get(2));
                    actualAmount = stageOrderObj.get(3);

                }

                // 统计所有订单号 统一更新还款订单的资方状态和还款时间
                stageOrderNos.add(stageOrderNo);
                List<StagePlan> stagePlans = null;
                if (!isOssFile) {
                    stagePlans = stagePlanService.getStagePlanByStageOrderNoAndStagePlanNo(stageOrderNo, stagePlanNo);
                } else {
                    stagePlans = stagePlanService.getStagePlans(stageOrderNo, Lists.newArrayList(Integer.valueOf(stageNo)));
                }
                if (!CollectionUtils.isEmpty(stagePlans)) {
                    stagePlans = stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equalsIgnoreCase(stagePlan.getHbStatus()) &&
                            StagePlanStatusEnum.LENDING.name().equalsIgnoreCase(stagePlan.getFundStatus())).collect(Collectors.toList());
                    if (!CollectionUtils.isEmpty(stagePlans)) {

                        List<Integer> stageNoList = stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList());

                        StagePlan sp = new StagePlan();
                        sp.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                        sp.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
                        sp.setFundRepaidTime(buyBackDate);
                        sp.setIsMargin(true);
                        sp.setActualAmount(Integer.parseInt(actualAmount));
                        StagePlanExample spe = new StagePlanExample();
                        spe.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                                .andStageNoIn(stageNoList)
                                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

                        stagePlanService.updateByExampleSelective(sp, spe);

                        clearingRepayService.markPreActualLabel(stagePlans.get(0).getFund(), stagePlans.get(0).getStageOrderNo(), stageNoList, ClearingRepayLabelEnum.BUYBACK);

                        realExecute++;
                    }

                }
            } catch (Exception e) {
                log.warn("该笔订单回购打标异常，{}", stageOrder, e);
            }

        }

        if (!CollectionUtils.isEmpty(stageOrderNos)) {
            StageOrder stageOrder = new StageOrder();
            stageOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            stageOrder.setFundRepayTime(DateTime.now().toDate());
            stageOrderService.updateByStageOrderNos(stageOrder, Lists.newArrayList(stageOrderNos));
        }

        log.info("本次回购打标完成,标请求数量为:{},实际执行数量为:{}", stageOrderList.size(), realExecute);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
