package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.zycfcv6;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Zycfcv6RepayFileAnalysisService 处理对客还款计划文件生成，上传给资方，以符合资方监管要求
 * @desc ：对客还款计划文件：B97
 * @auth ：majc
 * @date ：2024/12/10
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZYCFCV6)
public class Zycfcv6RepayFileAnalysisService extends AbstractRepayAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 组装文件头信息
     * 该方法用于创建一个JSON字符串，包含文件传输的基本信息，如行数、日期和金额
     * 这些信息将用于文件传输过程中的头部信息
     *
     * @param fileTransferBo 文件传输业务对象，包含文件传输所需的各项信息
     * @return 返回一个JSON字符串，包含组装好的文件头信息
     */
    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        // 创建一个JSONObject实例，用于存储文件头信息
        JSONObject headJson = new JSONObject();

        // 将文件内容的行数存储到JSON对象中
        headJson.put("sum_bs", fileTransferBo.getContentLineNum());

        // 将执行日期格式化为YYYY-MM-DD格式，并存储到JSON对象中
        headJson.put("sum_date", DateUtils.dateToString(fileTransferBo.getExecDate(), DateStyle.YYYY_MM_DD.getValue()));

        // 将总金额从分转换为元，并存储到JSON对象中
        headJson.put("deducted_amt", MoneyUtil.fen2Yuan(fileTransferBo.getTotalAmount()));

        // 返回JSON对象的字符串表示
        return headJson.toJSONString();
    }


    /**
     * 根据银行和执行日期获取源数据
     *
     * @param bank        银行名称，用于筛选交易日志
     * @param executeDate 执行日期，用于筛选交易日志
     * @return 返回包含汇总结果的列表，如果无数据则返回null
     * <p>
     * 该方法从交易日志中筛选出特定银行和日期的成功交易，
     * 计算总金额并组装每个交易的详细信息为JSON格式的列表
     */
    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        // 创建交易日志查询条件
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andResultEqualTo(StatusEnum.SUCCESS.name())
                .andTransTypeIn(Arrays.asList(TransType.INCOME.name(), TransType.REPAY.name()))
                .andMerchDateEqualTo(executeDate)
                .andBankEqualTo(bank);
        // 根据条件查询交易日志
        List<TransLog> transLogs = transLogService.selectTransLogsWithBlobs(transLogExample);
        // 如果交易日志为空，返回null
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        }
        // 初始化总金额为0
        AtomicInteger totalAmount = new AtomicInteger(0);
        // 创建列表用于存储每个交易的详细信息
        List<String> contentList = new ArrayList<>();
        // 遍历交易日志
        transLogs.stream().forEach(transLog -> {
            try {
                // 根据订单号获取分期订单信息
                StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(transLog.getStageOrderNo());
                // 如果订单不存在，抛出异常
                if (stageOrder == null) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + transLog.getStageOrderNo());
                }
                // 过滤联合贷的资方
                if (StringUtils.isNotBlank(stageOrder.getRespInfo())) {
                    OrderExtendBo orderExtendBo = JSON.parseObject(stageOrder.getRespInfo(), OrderExtendBo.class);
                    if (jointLoanService.isJointLoan(orderExtendBo)) {
                        return;
                    }
                }
                // 获取交易的开始和结束期数
                Integer beginStage = transLog.getBeginStage();
                Integer endStage = transLog.getEndStage();
                // 从开始期数到结束期数遍历每个还款计划
                // 根据订单号和期数获取还款计划
                RepayPlanItemBo repayPlan = repayPlanService.getRepayPlanByOrderNo(stageOrder.getStageOrderNo(), beginStage);
                List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
                // 解析交易的响应信息
                String respInfo = transLog.getRespInfo();
                JSONObject respJSon = JSONObject.parseObject(respInfo);
                // 获取用户信息
                UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
                // 创建JSON对象用于存储还款计划的详细信息
                JSONObject datJson = new JSONObject();
                datJson.put("cust_name", userInfo.getName());//姓名
                datJson.put("id_typ", "20");//证件类型
                datJson.put("id_no", userInfo.getIdentificationNo());//证件号码
//            datJson.put("setl_seq", "还款申请流水号");
                datJson.put("account_seq", respJSon.getJSONObject("repayExts").getString("fundRepayNo"));//合同编号
                datJson.put("loan_no", stageOrder.getLoanReceiptNo());//借据编号
                datJson.put("ps_perd_no", repayPlan.getStageNo().toString());//借据编号
                datJson.put("ps_due_dt", convertDate(repayPlan.getAgreedRepayDate()));
                datJson.put("act_due_dt", convertDate(repayPlan.getFundRepaidTime()));
                Integer sumDueTotalAmount = repayPlanItemBos.stream().filter(a -> beginStage <= a.getStageNo() && a.getStageNo() <= endStage).map(RepayPlanItemBo::getDueTotalAmount).reduce(Integer::sum).orElse(0);
                Integer sumDuePrincipal = repayPlanItemBos.stream().filter(a -> beginStage <= a.getStageNo() && a.getStageNo() <= endStage).map(RepayPlanItemBo::getDuePrincipal).reduce(Integer::sum).orElse(0);
                Integer sumActualRepaidTotalAmount = repayPlanItemBos.stream().filter(a -> beginStage <= a.getStageNo() && a.getStageNo() <= endStage).map(RepayPlanItemBo::getActualRepaidTotalAmount).reduce(Integer::sum).orElse(0);
                datJson.put("lastest_repay_amt", MoneyUtil.fen2Yuan(sumDueTotalAmount));
                datJson.put("ps_prcp_amt", MoneyUtil.fen2Yuan(sumDuePrincipal));
                datJson.put("is_partial_repayment", "N");
                datJson.put("act_repay_amt", MoneyUtil.fen2Yuan(sumActualRepaidTotalAmount));
                datJson.put("paym_mode", transLog.getBeginStage().equals(transLog.getEndStage()) ? "1" : "3");
                datJson.put("pay_sts", "1");
                // 累加总金额
                totalAmount.addAndGet(sumActualRepaidTotalAmount);
                // 将还款计划的详细信息添加到列表中
                contentList.add(datJson.toJSONString());
            } catch (Exception e) {
                log.warn("Zycfcv6RepayFileAnalysisService,{}", JSONObject.toJSONString(transLog), e);
                throw e;
            }
        });

        // 创建组装结果对象，包含总金额和内容列表
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().totalAmount(new BigDecimal(totalAmount.get())).contentList(contentList).build();
        // 返回包含单次组装结果JSON字符串的列表
        return Arrays.asList(JSONObject.toJSONString(singleAssembleResult));
    }
    /**
     * 将日期对象转换为指定格式的日期字符串
     * <p>
     * 此方法用于将一个日期对象转换为一个符合特定格式的字符串表示形式具体格式由DateStyle枚举类定义
     * 如果传入的日期对象为null，则方法返回null，以避免抛出异常
     *
     * @param date 日期对象，需要被转换为字符串
     * @return 日期字符串，如果输入为null则返回null
     */
    private String convertDate(Date date) {
        if (date == null) {
            return null;
        }
        return DateUtils.dateToString(date, DateStyle.YYYY_MM_DD.getValue());
    }
    /**
     * 分析函数，用于根据银行信息分析证据
     * 此函数的目的是对提供的证据进行分析，尽管当前实现直接返回证据参数，
     * 但预留此函数是为了未来可能的分析逻辑扩展
     *
     * @param bank     银行名称，用于未来可能的银行特定分析逻辑
     * @param evidence 证据信息，需要被分析的数据
     * @return         返回分析后的证据信息当前直接返回输入的证据参数
     */
    @Override
    public String analysis(String bank, String evidence) {
        return evidence;
    }
}
