package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.zycfcv6;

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
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.AbstractRepayPlanAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 *  Zycfcv6RepayPlanFileAnalysisService 处理放款后对客还款计划文件生成，上传给资方，以符合资方监管要求
 *  @desc  ：对客还款计划：B100
 *  @auth  ：majc
 *  @date  ：2024/12/10
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZYCFCV6)
public class Zycfcv6RepayPlanFileAnalysisService extends AbstractRepayPlanAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private JointLoanService jointLoanService;
    /**
     * 组装文件头信息
     * 该方法用于创建一个JSON字符串，其中包含了文件传输的一些元数据信息，如内容行数和执行日期
     * 这些信息用于在文件传输过程中标识和处理文件
     *
     * @param fileTransferBo 文件传输业务对象，包含了文件传输所需的基本信息
     * @return 返回一个包含文件头信息的JSON字符串
     */
    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        // 创建一个JSONObject实例用于存储文件头信息
        JSONObject headJson = new JSONObject();

        // 将文件内容的行数放入JSON对象中，作为数据量的标识
        headJson.put("sum_bs", fileTransferBo.getContentLineNum());

        // 将执行日期格式化为"YYYY-MM-DD"字符串后放入JSON对象，作为时间标识
        headJson.put("sum_dt", DateUtils.dateToString(fileTransferBo.getExecDate(), DateStyle.YYYY_MM_DD.getValue()));

        // 返回包含文件头信息的JSON字符串
        return headJson.toJSONString();
    }

    /**
     * 根据指定的银行和执行日期获取源数据
     *
     * @param bank 银行标识，用于区分不同的银行配置
     * @param executeDate 执行日期，用于查询成功的分期订单
     * @return 返回一个包含源数据的字符串列表，如果查询不到数据则返回null
     */
    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        // 查询指定日期成功的分期订单
        List<StageOrder> stageOrders = stageOrderService.querySuccessStageOrder(executeDate);
        // 如果分期订单列表为空，则直接返回null
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        }
        // 过滤掉联合贷的订单
        stageOrders = stageOrders.stream()
                .filter(stageOrder -> {
                    if (StringUtils.isBlank(stageOrder.getRespInfo())) {
                        return false;
                    }
                    JSONObject response = JSON.parseObject(stageOrder.getRespInfo());
                    return Boolean.FALSE.equals(response.getBoolean("jointLoan"));
                })
                .collect(Collectors.toList());

        List<String> contentList = new ArrayList<>();
                // 使用流处理将分期订单映射为所需的JSON字符串格式
        stageOrders.forEach(order -> {
            // 根据订单号获取详细的分期订单信息
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(order.getStageOrderNo());
            // 如果订单不存在，则抛出异常
            if (stageOrder == null) {
                throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + order.getStageOrderNo());
            }
            List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());

            // 获取用户申请信息
            UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
            List<LoanTermNewItemFeignV2> termList =  resourceMappingTool.getTermList(stageOrder.getUid(), stageOrder.getStageOrderNo());
            Map<String, Integer> guaranteeFeeMap = termList.stream().collect(Collectors.toMap(LoanTermNewItemFeignV2::getTermNo, v -> resourceMappingTool.getBnpOriSchAmt(BnpTypeEnum.GUARANTEE_FEE, v)));
            for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBos) {

                try {
                    // 创建一个JSON对象来存储借贷信息
                    JSONObject lendInfoJson = new JSONObject();
                    // 姓名
                    lendInfoJson.put("cust_name", userInfo.getName());
                    // 证件类型
                    lendInfoJson.put("id_typ", "20");
                    // 证件号码
                    lendInfoJson.put("id_no", userInfo.getIdentificationNo());
                    // 合同编号
                    lendInfoJson.put("cont_no", stageOrder.getFundAccountNo());
                    // 借据编号
                    lendInfoJson.put("loan_no", stageOrder.getLoanReceiptNo());
                    // 发起方业务流水号
                    lendInfoJson.put("cooppf_appl_cde", stageOrder.getTransSerial());
                    // 期次
                    lendInfoJson.put("ps_perd_no", repayPlanItemBo.getStageNo().toString());
                    // 还款日期
                    lendInfoJson.put("ps_due_dt", convertDate(repayPlanItemBo.getAgreedRepayDate()));
                    // 还款总额
                    lendInfoJson.put("lastest_repay_amt", MoneyUtil.fen2Yuan(IntegerMathUtil.add(repayPlanItemBo.getOrigDueTotalAmount(),guaranteeFeeMap.get(repayPlanItemBo.getStageNo().toString()))));
                    // 应还本金
                    lendInfoJson.put("ps_prcp_amt", MoneyUtil.fen2Yuan(repayPlanItemBo.getOrigDuePrincipal()));
                    // 应还利息
                    lendInfoJson.put("ps_norm_int", MoneyUtil.fen2Yuan(repayPlanItemBo.getOrigDueInterest()));
                    // 应还费用金额
                    lendInfoJson.put("ps_fee_amt", MoneyUtil.fen2Yuan(guaranteeFeeMap.get(repayPlanItemBo.getStageNo().toString())));
                    // 返回JSON字符串
                    contentList.add(lendInfoJson.toJSONString());
                } catch (Exception e) {
                    log.warn("Zycfcv6RepayPlanFileAnalysisService,{}", JSONObject.toJSONString(repayPlanItemBo), e);
                    throw e;
                }
            }
        });

        // 构建单个组装结果对象
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(contentList).build();
        // 返回包含单个组装结果的列表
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
