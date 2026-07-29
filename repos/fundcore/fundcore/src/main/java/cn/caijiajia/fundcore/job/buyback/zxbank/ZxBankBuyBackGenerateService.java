package cn.caijiajia.fundcore.job.buyback.zxbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginFileAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.v2.file.lanhaibank.LanHaiBankFileAnalysisProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static java.util.stream.Collectors.toList;

/**
 * 回购 还款文件 通知
 *
 * @Author wuhw
 * @Date 2022-05-04 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.ZXBANK, supportBanks = {BankEnum.ZXXWDBANK})
public class ZxBankBuyBackGenerateService extends AbstractBuyBackFileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StagePlan> buyBackPlans = getBuyBackPlans(bank, executeDate);
        return buyBackPlans.stream().map(stagePlan ->
                        stagePlan.getStageOrderNo() + SPLIT_SYMBOL + stagePlan.getStageNo())
                .collect(toList());
    }

    /**
     * 获取回购信息
     *
     * @param bank
     * @param execDt
     * @return
     */
    public List<StagePlan> getBuyBackPlans(String bank, Date execDt) {
        DateTime compensateEndDate = new DateTime(execDt).withTimeAtStartOfDay();
        List<StagePlan> buyBackPlanList = new ArrayList<>();
        StagePlanCondition condition = StagePlanCondition.builder()
                .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                .fundStatus(StagePlanStatusEnum.PAY_OFF.name())
                .hbRepaidTimeGreaterOrEqual(compensateEndDate.toDate())
                .hbRepaidTimeLessThan(compensateEndDate.plusDays(1).toDate())
                .fundPreStatus(ClearingRepayLabelEnum.BUYBACK.name())
                .build();

        buyBackPlanList.addAll(stagePlanService.listByCondition(condition));
        log.info("资方{}--DefaultBuyBackFileResolveService回购文件明细:{}", bank, JSON.toJSONString(buyBackPlanList));
        return buyBackPlanList;
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 分期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + stageOrderNo);
        }
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        StringBuilder sb = new StringBuilder();
        // 数据行
        sb.append("D").append("|");
        // 借据号
        sb.append(stagePlan.getLoanReceiptNo()).append("|");
        // 代偿期次
        sb.append(stagePlan.getStageNo()).append("|");
        //客户姓名
        sb.append(userInfo.getName()).append("|");
        //客户证件号
        sb.append(userInfo.getIdentificationNo()).append("|");
        //客户证件类型
        sb.append("ID_CARD").append("|");
        //本次还款计划开始日期
        sb.append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD)).append("|");
        //本次还款计划结束日期
        sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");
        //本期应还本金
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append("|");
        //本期应还利息
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append("|");
        // 本期应收罚息和服务费
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getDamageFee())).append("|");
        // 本期应收复利
        sb.append(MoneyUtil.fen2Yuan(0)).append("|");
        //出单日期
        sb.append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD)).append("|");
        //生成数据日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append("|");
        //本期应还本金余额
        sb.append(MoneyUtil.fen2Yuan(0)).append("|");
        //本期应还利息余额
        sb.append(MoneyUtil.fen2Yuan(0)).append("|");
        //本期应收罚息余额
        sb.append(MoneyUtil.fen2Yuan(0)).append("|");
        //本期状态
        sb.append("5").append("|");
        //本期结清日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD));
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().totalAmount(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).contentList(Collections.singletonList(sb.toString())).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo, Map<String, Object> ext) {
        return null;
    }

    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        return getFileFirstLine(fileTransferBo);
    }

    /**
     * 文件首行
     *
     * @param fileTransferBo
     * @return
     */
    private String getFileFirstLine(FileTransferBo fileTransferBo) {
//        String uuid =String.format("%s_%s_%s", fileTransferBo.getBank().toLowerCase(), ReconciliationConstant.BUY_BACK_SUM, fileTransferBo.getDateStr());;
        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder("H").append("|");
        // 流水号fileTransferBo.getBizSerial()
        fileFirstLine.append(fileTransferBo.getFileGenType().name().toLowerCase());
        fileFirstLine.append(DateFormatUtil.formatDateTime("yyyyMMdd", new Date())).append("|");
        // 渠道编号
        fileFirstLine.append(fileTransferBo.getBank().equals(BankEnum.ZXBANK.name()) ? "HBA" : "HBB").append("|");
        // 对账日期
        fileFirstLine.append(fileTransferBo.getDateStr()).append("|");
        // 还款总笔数
        fileFirstLine.append(fileTransferBo.getContentLineNum()).append("|");
        // 同步时间
        fileFirstLine.append(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
        return fileFirstLine.toString();
    }

    /**
     * 组装文件尾
     *
     * @param fileTransferBo 文件传输信息
     * @return 文件尾
     */
    @Override
    public String assembleFileTail(FileTransferBo fileTransferBo) {
        return getFileEndLine(fileTransferBo.getContentLineNum());
    }

    /**
     * 文件尾行
     *
     * @return
     */
    private String getFileEndLine(Integer size) {

        // 文件尾行
        StringBuilder fileEndLine = new StringBuilder("F").append("|");
        // 还款总笔数
        fileEndLine.append(size);

        return fileEndLine.toString();
    }
}
