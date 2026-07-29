package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 众邦银行放款对账
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.ZBBANK)
public class ZbbankRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private TransLogMapper transLogMapper;

    private static final String SPLIT = "|";
    private static final String SUCCESS = "00";
    private static final BigDecimal HUNDRED = new BigDecimal(100);

    /**
     * 1	合作渠道还款流水号	VA(64)		如果是代扣，可能无流水号
     * 2	我行还款流水号	    VA(64)
     * 3	借据号	        VA(30)
     * 4	还款完成时间	    VA(64)		yyyyMMddHHmmss
     * 5	还款期序	        N(17)		空值,此处未处理
     * 6	还款总金额	    N(17,2)
     * 7	还款状态	        VA(2)		00-成功
     * 8	当次还款本金	    N(17,2)
     * 9	当次还款利息	    N(17,2)
     * 10	当次还款罚息	    N(17,2)
     * 11	当次还款复利	    N(17,2)
     * 12	代扣标识	        VA(2)		 0-非代扣 1-代扣
     *      当FUND_SOURCE 为 DZ-垫资 UDZ-统一支付垫资 则取值1，否则取值0
     * 13	扣收类型	        VA(2)		 A-自动还款 M-主动还款
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {

        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            log.info("众邦银行还款对账行内容：{}", curLine);

            List<String> args = Lists.newArrayList(Splitter.on(SPLIT).split(curLine));
            List<JSONObject> lists = Lists.newArrayList();
            // 处理状态
            String repayStatus = args.get(6);
            //还款失败交易剔除
            if (!Objects.equals(SUCCESS, repayStatus)) {
                return lists;
            }
            // 借据号
            String transId = args.get(2);
            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(transId);
            if (Objects.isNull(stageOrder)) {
                return lists;
            }
            //还款总金额
            BigDecimal totalAmount = new BigDecimal(args.get(5)).multiply(HUNDRED);
            RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                    .transId(transId)
                    .transDate(DateUtils.stringToString(args.get(3).substring(0, 8), DateStyle.YYYYMMDD))
                    .originData(curLine)
                    .transStatus(TransResultStatus.SUCCESS)
                    .reconType(context.getReconType())
                    //还款总金额
                    .totalAmount(totalAmount)
                    //实还本金
                    .actualRepaidPrincipal(getValut(args.get(7)))
                    //实还利息
                    .actualRepaidInterest(getValut(args.get(8)))
                    //实还罚息
                    .actualRepaidPenalty(getValut(args.get(9)) + getValut(args.get(10)))
                    .build();

            //资方对账文件中没有给出单期/结清。根据translog endStage 来判断
            TransLogExample transLogExample = transLogService.getTransLogBySerialNo(args.get(0));
            List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
            //还款期次数
            repayReconInfo.setStage(transLogs.get(0).getBeginStage().toString());
            //U 单期还款 S 提前结清
            String repayType = "U";
            //如果translog中的endStage = 订单总期次，则认为结清
            if (!CollectionUtils.isEmpty(transLogs) && transLogs.get(0).getEndStage().equals(stageOrder.getTotalStage())){
                repayType = "S";
            }
            if (StringUtils.equals("S", repayType)) {
                lists.addAll(splitRepayReconInfo(repayReconInfo, stageOrder));
            } else {
                lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
            }
            return lists;
        }catch (Exception ex) {
            log.warn("众邦银行还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "众邦银行还款对账文件逐行解析发生异常");
        }

    }

    private Integer getValut(String val){
        return StringUtils.isEmpty(val) ? 0 : new BigDecimal(val).movePointRight(2).intValue();
    }

    protected List<JSONObject> splitRepayReconInfo(RepayReconInfo repayReconInfo, StageOrder stageOrder) {
        String stageOrderNo = stageOrder.getStageOrderNo();
        List<RepayReconInfo> repayReconInfos = Lists.newArrayList();
        Integer beginStage = Integer.valueOf(repayReconInfo.getStage());
        // 查询订单的还款计划，并倒序排列
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, IntStream.rangeClosed(beginStage,
                stageOrder.getTotalStage()).boxed().collect(Collectors.toList()));
        //分期倒叙排列
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo).reversed());
        // 除首期的所有本金和
        int remainTotalPrincipal = stagePlans.stream().filter(v -> !Objects.equals(beginStage, v.getStageNo())).mapToInt(StagePlan::getPrincipal).sum();
        // 首期还款总额 = 总额 - 除首期的所有本金和
        BigDecimal beginTotalAmount = repayReconInfo.getTotalAmount().subtract(new BigDecimal(remainTotalPrincipal));
        for (StagePlan stagePlan : stagePlans) {
            // 每一期的本金，不变
            BigDecimal principle = new BigDecimal(stagePlan.getPrincipal());
            RepayReconInfo reconInfo = RepayReconInfo.builder()
                    .transId(repayReconInfo.getTransId())
                    .reconType(repayReconInfo.getReconType())
                    .transDate(repayReconInfo.getTransDate())
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(repayReconInfo.getOriginData())
                    .stage(String.valueOf(stagePlan.getStageNo()))
                    .actualRepaidPrincipal(principle.intValue()) //实还本金
                    .build();

            // 当前期次号不等于结清开始期次，则利息，罚息，担保费都是0
            // 利息，罚息，担保费都落在首期上
            if (!Objects.equals(stagePlan.getStageNo(), beginStage)) {
                reconInfo.setTotalAmount(principle);
                reconInfo.setActualRepaidInterest(0);
                reconInfo.setActualRepaidPenalty(0);
            } else {
                reconInfo.setTotalAmount(beginTotalAmount);
                reconInfo.setActualRepaidInterest(repayReconInfo.getActualRepaidInterest()); //实还利息
                reconInfo.setActualRepaidPenalty(repayReconInfo.getActualRepaidPenalty());   //实还罚息
            }
            repayReconInfos.add(reconInfo);
        }

        log.info("订单{}处理整笔结清数据：{}", stageOrder.getStageOrderNo(), JSON.toJSONString(repayReconInfos));
        return repayReconInfos.stream()
                .map(repayRecon -> JSONObject.parseObject(JSONObject.toJSONString(repayRecon)))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }

}
