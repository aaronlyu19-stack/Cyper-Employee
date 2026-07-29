package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.bobank;

import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayTypeEnum;
import cn.caijiajia.fundcore.feign.cardengine.FeignCardService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.CardFCService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.bobank.BobankRepayGenerateService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.pipeline.v2.file.bobank.BobankFileAnalysisProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

/**
 * 代偿分期信息解析，E002
 */
@Slf4j
@Service
@SupportBank(BankEnum.BOBANK)
public class BobankRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {
    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
//    @Autowired
//    private FeignCardService feignCardService;
//    @Autowired
//    private CardFCService cardFCService;
    @Autowired
    private ObtainCardService obtainCardService;

    /**
     * 合作方标识，todo-gzz: error 临时后续环境需要问对方，后续需要改成配置项
     */
//    public static final String COOPERATE_ID = "000UC010000110355";
    // UAT
//    public static final String COOPERATE_ID = "000UC010000060613";
    // 生产
    public static final String COOPERATE_ID = "000UC010001128000";

    @Override
    public String analysis(String bank, String orderPlusStageNo) {

        if (BobankFileAnalysisProcess.FILE_FIRST_FLAG.equals(orderPlusStageNo)) {
            // 文件首行
            return getCompensationFileFirstLine();
        }

        if (BobankFileAnalysisProcess.FILE_END_FLAG.equals(orderPlusStageNo)) {
            // 文件尾行
            return getCompensationFileEndLine();
        }

        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        StringBuilder sb = new StringBuilder();
        // 数据行
        sb.append("D").append("|");
        // 合作方标识 - 固定值
        sb.append(COOPERATE_ID).append("|");
        // 借据号
        sb.append(stagePlan.getLoanReceiptNo()).append("|");
        // 还款期次，理赔(代偿)期次-(0-回购 正常期次-单次代偿 C-理赔) todo-gzz：后期如果支持回购此字段取值需要改
        sb.append(stagePlan.getStageNo()).append("|");
        // 总理赔(代偿)金额
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getTotalAmount())).append("|");
        // 理赔(代偿)本金金额
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getPrincipal())).append("|");
        // 理赔(代偿)利息金额
        sb.append(MoneyUtil.fen2Yuan(stagePlan.getInterest())).append("|");
        // 理赔(代偿)罚息总金额 (无罚息送 0.00 即可)
        sb.append("0.00").append("|");
        // 应理赔(代偿)日期，yyyymmdd  应理赔(代偿)日期是否为D+3日
        Date date = DateUtils.addDay(stagePlan.getRepayDate(), 3);
        sb.append(DateUtils.dateToString(date, DateStyle.YYYYMMDD)).append("|");
        // 实际理赔(代偿)日期，yyyymmdd，实际推送代偿确认文件的时间
        sb.append(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)).append("|");
        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
//        DefaultDebitCardResp defaultDebitCardResp = cardFCService.defaultRepayCardInfo(stageOrderNo, null, null);
//        if (defaultDebitCardResp != null) {
//            // 扣款卡号
//            sb.append(defaultDebitCardResp.getCardNo()).append("|");
//            // 扣款卡号归属行名称
//            sb.append(defaultDebitCardResp.getCardBankName()).append("|");
//        } else {
//            // 扣款卡号
//            sb.append(" ").append("|");
//            // 扣款卡号归属行名称
//            sb.append(" ").append("|");
//            log.warn("默认还款卡为null, uid={}", order.getUid());
//        }
        // 扣款卡号
        sb.append(order.getLendCardNo()).append("|");
        CardVo cardInfo = obtainCardService.getCardInfo(order.getLendCardNo());
        // 扣款卡号归属行名称
        String bankName = cardInfo !=null ? cardInfo.getBankName() : " ";
        sb.append(bankName).append("|");
        // 备用字段
        sb.append(" ").append("|");

        return sb.toString();

    }

    /**
     * 文件首行
     *
     * @return
     */
    private static String getCompensationFileFirstLine() {

        // 文件首行
        StringBuilder fileComFirstLine = new StringBuilder("H").append("|");
        // 流水号
        fileComFirstLine.append(StringUtils.remove(UUID.randomUUID().toString(), "-")).append("|");
        // 合作方标识
        fileComFirstLine.append(BobankRepayGenerateService.COOPERATE_ID).append("|");
        // 文件名
        String dateTime = DateUtils.dateToString(new Date(), "yyyyMMdd");
        fileComFirstLine.append(StringUtils.join("001", "_", BobankRepayGenerateService.COOPERATE_ID, "_", dateTime, "_", "E002", ".txt")).append("|");
        // 文件类型
        fileComFirstLine.append("E002").append("|");
        // 代偿总笔数
        fileComFirstLine.append(BobankFileAnalysisProcess.TOTAL_COUNT_FLAG).append("|");
        // 代偿总金额
        fileComFirstLine.append(BobankFileAnalysisProcess.TOTAL_AMOUNT_FLAG).append("|");
        // 请求执行日期,yyyymmdd
        fileComFirstLine.append(dateTime).append("|");
        // 执行开始时间, yyyymmddHHMMSS
        fileComFirstLine.append(" ").append("|");
        // 执行结束时间，yyyymmddHHMMSS
        fileComFirstLine.append(" ").append("|");
        // 扩展字段
        fileComFirstLine.append(" ").append("|");
        // 扩展字段
        fileComFirstLine.append(" ").append("|");

        return fileComFirstLine.toString();
    }

    /**
     * 文件尾行
     *
     * @return
     */
    private String getCompensationFileEndLine() {

        // 文件尾行
        StringBuilder fileEndLine = new StringBuilder("F").append("|");
        // 代偿总笔数
        fileEndLine.append(BobankFileAnalysisProcess.TOTAL_COUNT_FLAG);

        return fileEndLine.toString();
    }

}
