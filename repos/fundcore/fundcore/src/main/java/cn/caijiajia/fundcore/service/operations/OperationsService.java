package cn.caijiajia.fundcore.service.operations;

import cn.caijiajia.bankgateway.common.req.operations.QueryCreditInfoReq;
import cn.caijiajia.bankgateway.common.req.operations.QueryOrderInfoReq;
import cn.caijiajia.bankgateway.common.req.operations.QueryReconInfoReq;
import cn.caijiajia.bankgateway.common.req.operations.QueryTransInfoReq;
import cn.caijiajia.bankgateway.common.resp.operations.CreditInfoResp;
import cn.caijiajia.bankgateway.common.resp.operations.OrderInfoResp;
import cn.caijiajia.bankgateway.common.resp.operations.ReconInfoResp;
import cn.caijiajia.bankgateway.common.resp.operations.TransInfoResp;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.bizflow.process.domain.BfProcessInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfProcessInfoMapper;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.FirstLoanTagEnum;
import cn.caijiajia.fundcore.enums.UserTypeEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.constant.FundBizFlowProcessNameEnum;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.domain.fundrecon.LendRecon;
import cn.caijiajia.fundrecon.domain.fundrecon.LendReconExample;
import cn.caijiajia.fundrecon.domain.fundrecon.RepayRecon;
import cn.caijiajia.fundrecon.domain.fundrecon.RepayReconExample;
import cn.caijiajia.fundrecon.enums.*;
import cn.caijiajia.fundrecon.mapper.fundrecon.LendReconMapper;
import cn.caijiajia.fundrecon.mapper.fundrecon.RepayReconMapper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Created by huangshimin on 2023-04-13.
 */
@Service
public class OperationsService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private BfProcessInfoMapper bfProcessInfoMapper;

    @Autowired
    private LendReconMapper lendReconMapper;

    @Autowired
    private RepayReconMapper repayReconMapper;


    /**
     * 查询订单层信息
     *
     * @param req
     * @return
     */
    public OrderInfoResp queryOrderInfo(QueryOrderInfoReq req) {

        StageOrder stageOrder = getStageOrder(req.getBizSerial(), req.getStageOrderNo(), req.getLoanReceiptNo(), req.getLendApplyNo());
        if (stageOrder != null) {
            OrderInfoResp orderInfoResp = new OrderInfoResp();

            FundsPartner fundsPartner = getFundsPartner(stageOrder.getFund(), stageOrder.getAssetId());

            BeanUtils.copyProperties(stageOrder, orderInfoResp);
            // 交易日期
            orderInfoResp.setTransDate(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD));
            // 对客结清时间
            orderInfoResp.setSettleTime(DateUtils.dateToString(stageOrder.getSettleUpAt(), DateStyle.YYYY_MM_DD));
            // 资方结清时间
            orderInfoResp.setFundSettleTime(DateUtils.dateToString(stageOrder.getFundRepayTime(), DateStyle.YYYY_MM_DD));
            // 订单创建时间
            orderInfoResp.setCreatedTime(DateUtils.dateToString(stageOrder.getCreatedAt(), DateStyle.YYYY_MM_DD));
            // 订单更新时间呢
            orderInfoResp.setUpdatedTime(DateUtils.dateToString(stageOrder.getUpdatedAt(), DateStyle.YYYY_MM_DD));

            // 转换首复借描述
            if (StringUtils.isBlank(stageOrder.getFirstLoanTag())) {
                orderInfoResp.setFirstLoanTag(FirstLoanTagEnum.getFirstLoanEnum(stageOrder.getFirstLoanTag()).getMessage());
            }
            // 对客状态
            orderInfoResp.setHbStatus(BankPlanStatusEnum.valueOf(stageOrder.getHbStatus()).getDesc());
            // 对资状态
            orderInfoResp.setFundStatus(BankPlanStatusEnum.valueOf(stageOrder.getFundStatus()).getDesc());
            // 新老户
            orderInfoResp.setUserType(UserTypeEnum.valueOf(stageOrder.getUserType()).getMessage());
            // 资方名称
            orderInfoResp.setFund(fundsPartner.getBankName());
            // 资金包名称
            orderInfoResp.setAssetId(fundsPartner.getAssetName());

            return orderInfoResp;

        }

        return null;
    }


    /**
     * 获取用户授信信息
     *
     * @param req
     * @return
     */
    public CreditInfoResp queryCreditInfo(QueryCreditInfoReq req) {
        CreditInfo creditInfo = getCreditInfo(req.getUid(), req.getCreditApplyNo(), req.getFundCreditNo());
        if (creditInfo != null) {
            CreditInfoResp creditInfoResp = new CreditInfoResp();

            FundsPartner fundsPartner = getFundsPartner(creditInfo.getChannel(), null);


            BeanUtils.copyProperties(creditInfo, creditInfoResp);
            // 授信渠道
            creditInfoResp.setChannel(fundsPartner.getBankName());
            // 授信状态
            creditInfoResp.setCreditStatus("");
            // 账户状态
            creditInfoResp.setAccountStatus(StringUtils.isBlank(creditInfo.getAccountStatus()) ? null : AccountStatusEnum.accountCode2Enum(creditInfo.getAccountStatus()).getMessage());
            // 新老户
            creditInfoResp.setUserType(UserTypeEnum.valueOf(creditInfo.getUserType()).getMessage());

            return creditInfoResp;
        }
        return null;
    }


    public TransInfoResp queryTransInfo(QueryTransInfoReq req) {
        if (StringUtils.isNotBlank(req.getLoanReceiptNo())) {
            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(req.getLoanReceiptNo());
            req.setStageOrderNo(order.getStageOrderNo());
        }

        List<TransLog> transLogList = getTransLogList(req.getBizSerial(), req.getStageOrderNo(), req.getStageNo(), req.getTransType());

        if (CollectionUtils.isNotEmpty(transLogList)) {
            List<TransInfoResp.TransData> transDataList = new ArrayList<>();
            for (TransLog transLog : transLogList) {
                TransInfoResp.TransData transData = new TransInfoResp.TransData();
                // translog交易信息
                BeanUtils.copyProperties(transLog, transData);

                // todo 后续迁移1.5需要有变动
                List<BfProcessInfo> processInfos = queryProcessInfo(transLog.getBizSerial());
                if (CollectionUtils.isNotEmpty(processInfos)) {
                    // 交易流程process信息
                    transData.setFlowProcessList(covertBeanName(processInfos));
                }

                transDataList.add(transData);
            }

            TransInfoResp transInfoResp = new TransInfoResp();
            transInfoResp.setTransDataList(transDataList);
            return transInfoResp;
        }

        return null;
    }


    public ReconInfoResp queryReconInfo(QueryReconInfoReq req) {
        StageOrder stageOrder = getStageOrder(null, req.getStageOrderNo(), req.getLoanReceiptNo(), null);
        if (stageOrder != null) {
            FundsPartner fundsPartner = getFundsPartner(stageOrder.getFund(), stageOrder.getAssetId());

            List<LendRecon> lendRecons = queryLendReconInfo(stageOrder.getLoanReceiptNo());

            List<ReconInfoResp.LendReconInfo> lendReconInfoLists = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(lendRecons)) {

                lendRecons.forEach(lendRecon -> {
                    ReconInfoResp.LendReconInfo lendReconInfo = new ReconInfoResp.LendReconInfo();
                    BeanUtils.copyProperties(lendRecon, lendReconInfo);
                    // 对账处理状态
                    lendReconInfo.setFlowStatus(ReconFlowStatus.valueOf(lendRecon.getFlowStatus()).getDesc());
                    // 对账结果
                    lendReconInfo.setReconResult(ReconResultType.valueOf(lendRecon.getReconResult()).getDesc());
                    // 放款成功日期
                    lendReconInfo.setTransDate(DateUtils.dateToString(lendRecon.getTransDate(), DateStyle.YYYY_MM_DD));
                    // 对账文件所在日期
                    lendReconInfo.setReconDate(DateUtils.dateToString(lendRecon.getReconDate(), DateStyle.YYYY_MM_DD));

                    // 首复借
                    if (lendRecon.getFirstLoanTag() != null) {
                        lendReconInfo.setFirstLoanTag(FirstLoanTagEnum.getFirstLoanEnum(String.valueOf(lendRecon.getFirstLoanTag())).getMessage());
                    }

                    lendReconInfoLists.add(lendReconInfo);
                });
            }

            List<RepayRecon> repayRecons = queryRepayReconInfo(stageOrder.getLoanReceiptNo());

            List<ReconInfoResp.RepayReconInfo> repayReconInfoLists = new ArrayList<>();

            if (CollectionUtils.isNotEmpty(repayRecons)) {
                repayRecons.forEach(repayRecon -> {
                    ReconInfoResp.RepayReconInfo repayReconInfo = new ReconInfoResp.RepayReconInfo();
                    BeanUtils.copyProperties(repayRecon, repayReconInfo);
                    // 对账处理状态
                    repayReconInfo.setFlowStatus(ReconFlowStatus.valueOf(repayRecon.getFlowStatus()).getDesc());
                    // 对账结果
                    repayReconInfo.setReconResult(ReconResultType.valueOf(repayRecon.getReconResult()).getDesc());
                    // 还款状态
                    repayReconInfo.setTransStatus(RepayReconTransStatus.valueOf(repayRecon.getTransStatus()).getDesc());
                    // 结清状态
                    repayReconInfo.setSettleStatus(RepayReconSettleStatus.valueOf(repayRecon.getSettleStatus()).getDesc());

                    // TODO FUNDRECON加一个还款类型枚举
//                    repayReconInfo.setRepayType();
                    // 还款方式
                    repayReconInfo.setRepayMode(ReconRepayMode.valueOf(repayRecon.getRepayMode()).getDesc());
                    // 实结类型
                    repayReconInfo.setActualType(RepayActualType.valueOf(repayRecon.getActualType()).getDesc());
                    // 对账文件类型
                    repayReconInfo.setReconFileType(ReconFileType.valueOf(repayRecon.getReconFileType()).getDesc());
                    // 还款成功日期
                    repayReconInfo.setTransDate(DateUtils.dateToString(repayRecon.getTransDate(), DateStyle.YYYY_MM_DD));
                    // 对账文件所在日期
                    repayReconInfo.setReconDate(DateUtils.dateToString(repayRecon.getReconDate(), DateStyle.YYYY_MM_DD));


                    repayReconInfoLists.add(repayReconInfo);
                });
            }
            ReconInfoResp reconInfoResp = new ReconInfoResp();
            reconInfoResp.setLendReconInfoList(lendReconInfoLists);
            reconInfoResp.setRepayReconInfoList(repayReconInfoLists);

            return reconInfoResp;

        }

        return null;
    }

    private List<LendRecon> queryLendReconInfo(String loanNo) {
        LendReconExample lendReconExample = new LendReconExample();
        lendReconExample.createCriteria().andBankTransNoEqualTo(loanNo);
        return lendReconMapper.selectByExample(lendReconExample);
    }

    private List<LendRecon> queryLendReconInfoByTransNo(String transNo) {
        LendReconExample lendReconExample = new LendReconExample();
        lendReconExample.createCriteria().andTransNoEqualTo(transNo);
        return lendReconMapper.selectByExample(lendReconExample);
    }

    private List<RepayRecon> queryRepayReconInfo(String loanNo) {
        RepayReconExample repayReconExample = new RepayReconExample();
        repayReconExample.createCriteria().andBankTransNoEqualTo(loanNo);
        return repayReconMapper.selectByExample(repayReconExample);
    }

    /**
     * 根据订单查找对应的放款文件数据
     * 1.先根据借据号找
     * 2.借据号没有在根据放款流水号找
     * 3.都没有返回null
     * @param stageOrder 订单
     * @return 放款对账数据
     */
    public LendRecon getLendReconByStageOrder(StageOrder stageOrder) {
        LendRecon result;
        result = queryLendReconInfo(stageOrder.getLoanReceiptNo()).stream().filter(item -> item.getBankTransNo().equals(stageOrder.getLoanReceiptNo())).findFirst().orElse(null);
        if (Objects.isNull(result)) {
            result = queryLendReconInfoByTransNo(stageOrder.getTransSerial()).stream().filter(item -> item.getTransNo().equals(stageOrder.getTransSerial())).findFirst().orElse(null);
        }
        return result;
    }


    private List<TransInfoResp.TransProcess> covertBeanName(List<BfProcessInfo> processInfos) {
        List<TransInfoResp.TransProcess> flowProcessList = new ArrayList<>();
        processInfos.forEach(process -> {
            TransInfoResp.TransProcess flowProcess = new TransInfoResp.TransProcess();
            BeanUtils.copyProperties(process, flowProcess);
            if (FundBizFlowProcessNameEnum.fundBizFlowProcessNameEnum(process.getBeanName()) != null) {
                flowProcess.setBeanName(FundBizFlowProcessNameEnum.valueOf(process.getBeanName()).getDesc());
                flowProcess.setExecStatus(BizFlowStatus.valueOf(process.getExecStatus()).getDesc());
            }
            flowProcessList.add(flowProcess);
        });

        return flowProcessList;
    }

    private List<BfProcessInfo> queryProcessInfo(String bizSerial) {
        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria().andBizSerialEqualTo(bizSerial);
        bfProcessInfoExample.setOrderByClause("id desc limit 10");
        return bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
    }


    /**
     * 获取资方、资金包名称
     *
     * @param fund
     * @param assetId
     * @return
     */
    private FundsPartner getFundsPartner(String fund, String assetId) {
        return fundConfigService.getFundsPartner(fund, assetId);
    }


    private StageOrder getStageOrder(String bizSerial, String orderNo, String loanNo, String lendApplyNo) {
        StageOrder stageOrder = null;
        if (StringUtils.isNotBlank(bizSerial)) {
            stageOrder = stageOrderService.getStageOrderBizSerial(bizSerial);
        } else if (StringUtils.isNotBlank(orderNo)) {
            stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        } else if (StringUtils.isNotBlank(loanNo)) {
            stageOrder = stageOrderService.getStageOrderByLoanReceiptNo(loanNo);
        } else if (StringUtils.isNotBlank("")) {
            stageOrder = stageOrderService.getStageOrderByTransSerial(lendApplyNo);
        }

        return stageOrder;
    }


    private CreditInfo getCreditInfo(String uid, String creditApplyNo, String fundCreditNo) {
        CreditInfo creditInfo = null;
        if (StringUtils.isNotBlank(uid)) {
            creditInfo = creditInfoService.queryCreditInfoByUid(uid);
        } else if (StringUtils.isNotBlank(creditApplyNo)) {
            creditInfo = creditInfoService.getCreditInfoByRsv1(creditApplyNo);
        } else if (StringUtils.isNotBlank(fundCreditNo)) {
            creditInfo = creditInfoService.getCreditInfoByCreditNo(fundCreditNo);
        }

        return creditInfo;
    }

    private List<TransLog> getTransLogList(String bizSerial, String stageOrderNo, Integer stageNo, String transType) {
        TransLog transLog = null;
        if (StringUtils.isNotBlank(bizSerial)) {
            transLog = transLogService.findTransLogByBizSerial(bizSerial);
        }

        List<TransLog> transLogList = Lists.newArrayList();
        if (transLog != null) {
            transLogList.add(transLog);
        }

        if (CollectionUtils.isEmpty(transLogList) && StringUtils.isNotBlank(stageOrderNo)) {
            transLogList = transLogService.queryLogByOrderNoAndStage(stageOrderNo, stageNo);
        }

        return transLogList;
    }
}
