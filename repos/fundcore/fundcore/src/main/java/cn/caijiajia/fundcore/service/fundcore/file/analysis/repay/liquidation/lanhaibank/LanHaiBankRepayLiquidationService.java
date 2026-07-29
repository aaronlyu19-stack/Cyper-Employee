package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.liquidation.lanhaibank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.liquidation.AbstractLiquidationFileAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.pipeline.v2.file.lanhaibank.LanHaiBankFileAnalysisProcess;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 蓝海清算文件生成
 *
 * @author liuhai
 * @Date : 2023/5/15
 */
@Slf4j
@Service
@SupportBank(BankEnum.LANHAIBANK)
public class LanHaiBankRepayLiquidationService extends AbstractLiquidationFileAnalysisService {
    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainCardService obtainCardService;

    private String cooprateId;

    @Override
    public String analysis(String bank, String evidence) {
        return "";


    }

    @Override
    public String analysis(String bank, String orderPlusStageNo, Map<String, Object> ext) {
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

        // 判断核心是否入账成功
        List<LoanIncomeInfoLog> loanIncomeInfoLogList = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(plan.getStageOrderNo(), plan.getStageNo());

        if (CollectionUtils.isEmpty(loanIncomeInfoLogList)) {
            log.warn("没有入账记录,orderNo:{},stageNo:{}", plan.getStageOrderNo(), plan.getStageNo());
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_LOAN_ERROR_CODE, StringUtils.join(ErrorResponse.STAGE_PLAN_LOAN_ERROR_MASSAGE + ",stageOrderNo=", stageOrderNo));
        }

        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        TransLog log = transLogService.findTransLogByBizSerial(loanIncomeInfoLogList.get(0).getBizSeiral());

        StringBuilder sb = new StringBuilder();

        // 数据行
        sb.append("D").append("|");
        // 合作方标识 - 固定值
        sb.append(cooprateId).append("|");
        // 借据号
        sb.append(plan.getLoanReceiptNo()).append("|");
        // 还款流水号
        if (log.getSerialNo() == null) {
            String transSerino = log.getBizSerial() + "-" + stageNo;
            sb.append(String.join("", "LHD002", transSerino)).append("|");
        } else {
            sb.append(log.getSerialNo()).append("|");
        }
        // 还款日期，格式：yyyyMMdd
        sb.append(ext.get("fileDate").toString()).append("|");
        String lineFlag = "OFFLINE".equals(log.getSubTransType()) ? "Y" : "N";
        String settlementSerial = "";
        if ("N".equals(lineFlag)) {
            if(log.getSerialNo() != null) {
                //解析respon_info获取第三方流水号
                RepayResult repayResult = JSONObject.parseObject(log.getRespInfo(), RepayResult.class);
                settlementSerial = repayResult.getSettlementSerial() ;
            }else{
              IncomeNotify incomeNotify= JSONObject.parseObject(log.getRespInfo(), IncomeNotify.class);
                if (StringUtils.isNotBlank(incomeNotify.getExt())) {
                    JSONObject extJson = JSON.parseObject(incomeNotify.getExt());
                    settlementSerial = (String) extJson.getOrDefault("settlementSerial", "");
                }
            }
        }
        //是否线下还款啊 Y-是，N-否
        sb.append(lineFlag).append("|");
        //清算交易编号(线下还款不传，线上还款传)
        String no = "Y".equals(lineFlag) ? "" : settlementSerial;
        sb.append(no).append("|");
        //扣款时间 yyyy-mm-dd HH:MM:SS
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(log.getCreatedAt());
        sb.append(time);
        return sb.toString();
    }


    /**
     * 文件首行
     *
     * @param fileDate
     * @return
     */
    private String getFileFirstLine(String fileDate) {
        Map<String, Object> map = configs.getBankProperties().get("LANHAIBANK");
        cooprateId = map.getOrDefault("cooprateId", "").toString();
        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder("H").append("|");
        // 流水号
        fileFirstLine.append(StringUtils.remove(UUID.randomUUID().toString(), "-")).append("|");
        // 合作方标识
        fileFirstLine.append(cooprateId).append("|");
        // 文件名
        fileFirstLine.append(StringUtils.join("001", "_", cooprateId, "_", fileDate, "_", "C002", ".txt")).append("|");
        // 文件类型
        fileFirstLine.append("C002").append("|");
        // 还款总笔数
        fileFirstLine.append(LanHaiBankFileAnalysisProcess.TOTAL_COUNT_FLAG).append("|");
        // 还款总金额
        fileFirstLine.append("|");
        // 请求执行日期,yyyymmdd
        fileFirstLine.append(fileDate).append("|");
        // 执行开始时间, yyyymmddHHMMSS
        fileFirstLine.append("|");
        // 执行结束时间，yyyymmddHHMMSS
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
