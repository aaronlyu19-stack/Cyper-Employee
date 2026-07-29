package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.zycfcv6;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.afterloan.StandRepayDetailLogBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginFileAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.afterloan.FundStandRepayDetailLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Zycfcv6MarginFileAnalysisService 处理代偿后还款计划文件生成，上传给资方，以符合资方监管要求
 * @desc ：中原六期代偿后的还款文件：B101
 * @auth ：majc
 * @date ：2024/12/10
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.ZYCFCV6)
public class Zycfcv6MarginFileAnalysisService extends AbstractMarginFileAnalysisService {


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private FundStandRepayDetailLogService fundStandRepayDetailLogService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private JointLoanService jointLoanService;
    /**
     * 组装文件头信息
     * 该方法用于创建一个JSON字符串，其中包含了文件传输的一些元数据信息，如内容行数和执行日期
     * @param fileTransferBo 文件传输业务对象，包含了文件传输所需的必要信息
     * @return 返回一个包含文件头信息的JSON字符串
     */
    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        JSONObject headJson = new JSONObject();
        headJson.put("sum_bs", fileTransferBo.getContentLineNum());
        headJson.put("sum_dt", DateUtils.dateToString(fileTransferBo.getExecDate(), DateStyle.YYYY_MM_DD.getValue()));
        return headJson.toJSONString();
    }


    /**
     * 根据银行和执行日期获取源数据
     *
     * @param bank 银行名称，用于筛选还款计划
     * @param executeDate 执行日期，用于筛选还款计划
     * @return 返回包含源数据的字符串列表，如果无数据则返回null
     */
    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andFundEqualTo(bank)
                .andHbRepaidTimeBetween(new DateTime(executeDate).withTimeAtStartOfDay().toDate(), new DateTime(executeDate).plusDays(1).withTimeAtStartOfDay().toDate())
                .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                .andActualLabelEqualTo(ClearingRepayLabelEnum.COMPENSATORY.getCode());
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listByExample(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            return null;
        }
        List<String> contentList = new ArrayList<>();
        repayPlanItemBos.stream().forEach(repayPlanItemBo -> {
            try {
                StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(repayPlanItemBo.getStageOrderNo());
                if (stageOrder == null) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + repayPlanItemBo.getStageOrderNo());
                }
                // 过滤联合贷的资方
                if (StringUtils.isNotBlank(stageOrder.getRespInfo())) {
                    OrderExtendBo orderExtendBo = JSON.parseObject(stageOrder.getRespInfo(), OrderExtendBo.class);
                    if (jointLoanService.isJointLoan(orderExtendBo)) {
                        return;
                    }
                }
                StandRepayDetailLogBo standRepayDetailLog = fundStandRepayDetailLogService.getStandRepayDetailLog(stageOrder.getStageOrderNo(), repayPlanItemBo.getStageNo());
                UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
                JSONObject datJson = new JSONObject();
                datJson.put("cust_name", userInfo.getName());//姓名
                datJson.put("id_typ", "20");//证件类型
                datJson.put("id_no", userInfo.getIdentificationNo());//证件号码
//            datJson.put("setl_seq", "还款申请流水号");
                datJson.put("loan_no", stageOrder.getLoanReceiptNo());//借据编号
                // 发起方业务流水号
                datJson.put("cooppf_appl_cde", StringUtils.join(standRepayDetailLog.getLastIncomeSerial(), repayPlanItemBo.getStageNo()));
                datJson.put("setl_create_dt", DateUtils.dateToString(repayPlanItemBo.getHbRepaidTime(), DateStyle.YYYYMMDDHHMMSS));
                datJson.put("hk_typ", "03");
                datJson.put("hk_sts", "01");
                datJson.put("settl_typ", "05");
                datJson.put("setl_perd_no", repayPlanItemBo.getStageNo().toString());
                datJson.put("setl_category", "01");
                datJson.put("setl_ind", StageOrderStatus.PAY_OFF.name().equals(stageOrder.getHbStatus()) ? "Y" : "N");
                datJson.put("ps_due_dt", convertDate(repayPlanItemBo.getAgreedRepayDate()));
                datJson.put("ps_amount", MoneyUtil.fen2Yuan(standRepayDetailLog.getActualRepaidTotalAmount()));
                datJson.put("ps_principal", MoneyUtil.fen2Yuan(standRepayDetailLog.getActualRepaidPrincipal()));
                datJson.put("ps_interest", MoneyUtil.fen2Yuan(standRepayDetailLog.getActualRepaidInterest()));
                datJson.put("ps_overdue", MoneyUtil.fen2Yuan(standRepayDetailLog.getActualRepaidPenalty()));
                datJson.put("ps_fee", MoneyUtil.fen2Yuan(standRepayDetailLog.getDueWarrantyFee()));
                datJson.put("setl_amount", MoneyUtil.fen2Yuan(standRepayDetailLog.getActualRepaidTotalAmount()));
                datJson.put("setl_principal", MoneyUtil.fen2Yuan(standRepayDetailLog.getActualRepaidPrincipal()));
                datJson.put("setl_interest", MoneyUtil.fen2Yuan(standRepayDetailLog.getActualRepaidInterest()));
                datJson.put("setl_overdue", MoneyUtil.fen2Yuan(standRepayDetailLog.getActualRepaidPenalty()));
                datJson.put("setl_fee", MoneyUtil.fen2Yuan(IntegerMathUtil.add(standRepayDetailLog.getDueWarrantyFee())));
                contentList.add(datJson.toJSONString());
            } catch (CjjServerException e) {
                log.warn("Zycfcv6RepayFileAnalysisService,{}",JSONObject.toJSONString(repayPlanItemBo),e);
                throw e;
            }

        });

        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(contentList).build();
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));
    }

    private String convertDate(Date date) {
        if (date == null) {
            return null;
        }
        return DateUtils.dateToString(date, DateStyle.YYYY_MM_DD.getValue());
    }

    @Override
    public String analysis(String bank, String evidence) {
        return evidence;
    }
}
























