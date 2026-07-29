package cn.caijiajia.fundcore.service.fundcore.jointloan;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.LendSuccessUpdateBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static org.springframework.transaction.annotation.Propagation.REQUIRES_NEW;

/**
 * 子借据仓库服务类，负责处理联合贷子借据相关的数据库操作，
 * 包括更新订单状态、记录交易日志、插入子借据信息等功能。
 *
 * @author 黄士民
 * @date 2025/5/21 10:30
 */
@Service
public class SubLoanReceiptRepository {

    @Autowired
    private LendLogService lendLogService;

    @Autowired
    private CreditChangeService creditChangeService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private SubLoanReceiptService subLoanReceiptService;


    /**
     * 事务性方法，将订单状态更新为失败状态
     *
     * @param lendForm    放款请求表单，包含放款相关的基本信息
     * @param lendTransBo 放款业务流上下文对象，包含放款处理过程中的参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderToFail(LendForm lendForm, LendTransBo lendTransBo) {
        // 从放款业务流上下文中获取放款结果
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        // 更新放款失败信息到日志中
        lendLogService.updateFailLendInfo(lendForm.getBizSerial(),
                lendForm.getStageOrderNo(),
                lendResult.getRetMsg(), lendTransBo);
        // 发送放款失败消息
        lendLogService.sendMessage(lendForm, lendResult.getRetMsg(), lendTransBo.getApplyNo());
        // 记录牵头行放款失败的交易日志
        insertLeadBankLendTransLog(lendForm, lendTransBo.getLendProcess());
    }


    /**
     * 事务性方法，将订单状态更新为失败状态
     *
     * @param lendForm    放款请求表单，包含放款相关的基本信息
     * @param lendTransBo 放款业务流上下文对象，包含放款处理过程中的参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void jointBankUpdateOrderToFail(LendForm lendForm, LendTransBo lendTransBo) {
        // 从放款业务流上下文中获取放款结果
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        // 更新放款失败信息到日志中
        lendLogService.updateFailLendInfo(lendForm.getBizSerial(),
                lendForm.getStageOrderNo(),
                lendResult.getRetMsg(), lendTransBo);
        // 发送放款失败消息
        lendLogService.sendMessage(lendForm, lendResult.getRetMsg(), lendTransBo.getApplyNo());
        // 记录联合行放款失败的交易日志
        insertJointBankLendTransLog(lendForm, lendTransBo.getLendProcess());
    }


    /**
     * 记录联合行放款结果，在 transLog 表中插入一条记录
     * <p>
     * 订单号不能落
     * bizSerial不能和主的一样
     * assetId设置为虚拟的子资金包
     *
     * @param lendForm    放款请求参数，包含业务流水号、银行等信息
     * @param lendProcess 放款流程参数，包含状态和返回消息
     */
    public void insertJointBankLendTransLog(LendForm lendForm, LendProcessParam lendProcess) {
        OrderExtendBo orderExtendBo = queryOrderExtendBo(lendForm.getStageOrderNo());
        QuotaHandleResult lendResult = lendProcess.getLendResult();
        TransLog masterLog = transLogService.queryTransLogByBizSerialAndBank(lendForm.getBizSerial(), lendForm.getBank());
        TransLog subLog = new TransLog();
        // 流水号按照主流水号+子资方编号
        String bizSerial = lendForm.getStageOrderNo() + "_" + orderExtendBo.getJointBank();
        subLog.setTransSerial(UUID.randomUUID().toString());
        subLog.setBizSerial(bizSerial);
        // 设置为主流水号，后续使用这个字段关联
        subLog.setParentSerial(masterLog.getBizSerial());
        subLog.setTransType(TranType.LEND.toString());
        // 子交易设置为子资方_LEND
        subLog.setSubTransType(orderExtendBo.getJointBank() + "_" + TranType.LEND);
        subLog.setCardNo(masterLog.getCardNo());
        // 如果放款失败认为失败，成功记录成功数据
        subLog.setResult(StatusEnum.FAIL == lendResult.getStatus() ? TransResultStatus.FAILED.toString() : TransResultStatus.SUCCESS.toString());
        subLog.setMessage(lendResult.getRetMsg());
        subLog.setUid(lendForm.getUid());
        // 联合行返回实际放款成功金额,默认取上下文的
        subLog.setAmount(lendResult.getUseAmt() == null ? lendProcess.getJointBankBo().getSubLoanDueLoanAmount() : lendResult.getUseAmt());
        // 这边落的还是主bank
        subLog.setBank(lendForm.getBank());
        // 虚拟的子资金包
        subLog.setAssetId(orderExtendBo.getJointAssetId());
        subLog.setName(lendForm.getCustName());
        subLog.setMerchDate(Optional.ofNullable(lendResult.getActualLendDt()).orElse(new Date()));
        // 创建时间保存联合行放款申请时间
        subLog.setCreatedAt(lendProcess.getLendApplyTime());
        transLogService.insertSelective(subLog);
    }

    /**
     * 记录牵头行放款结果到交易日志中
     *
     * @param lendForm    放款请求参数，包含放款业务的基本信息
     * @param lendProcess 放款参数，包含放款状态和返回信息
     */
    public void insertLeadBankLendTransLog(LendForm lendForm, LendProcessParam lendProcess) {
        QuotaHandleResult lendResult = lendProcess.getLendResult();
        // 根据业务流水号和银行查询主交易日志
        TransLog masterLog = transLogService.queryTransLogByBizSerialAndBank(lendForm.getBizSerial(), lendForm.getBank());
        // 获取订单的扩展字段信息
        OrderExtendBo orderExtendBo = queryOrderExtendBo(lendForm.getStageOrderNo());
        // 创建子交易日志对象
        TransLog subLog = new TransLog();
        // 生成子交易的业务流水号
        String bizSerial = lendForm.getStageOrderNo() + "_" + orderExtendBo.getLeadBank();
        subLog.setTransSerial(UUID.randomUUID().toString());
        subLog.setBizSerial(bizSerial);
        subLog.setParentSerial(masterLog.getBizSerial());
        // 设置交易类型为放款
        subLog.setTransType(TranType.LEND.toString());
        // 设置子交易类型为牵头行放款
        subLog.setSubTransType(orderExtendBo.getLeadBank() + "_" + TranType.LEND);
        subLog.setCardNo(masterLog.getCardNo());
        // 根据放款结果设置交易结果状态
        subLog.setResult(StatusEnum.FAIL == lendResult.getStatus() ? TransResultStatus.FAILED.toString() : TransResultStatus.SUCCESS.toString());
        subLog.setMessage(lendResult.getRetMsg());
        subLog.setUid(lendForm.getUid());
        subLog.setAmount(lendProcess.getLeadBankBo().getSubLoanDueLoanAmount());
        subLog.setBank(lendForm.getBank());
        subLog.setAssetId(orderExtendBo.getLeadAssetId());
        subLog.setName(lendForm.getCustName());
        // 创建时间保存牵头行放款申请时间
        subLog.setCreatedAt(lendProcess.getLendApplyTime());
        subLog.setMerchDate(Optional.ofNullable(lendResult.getActualLendDt()).orElse(new Date()));
        // 插入子交易日志到数据库
        transLogService.insertSelective(subLog);
    }


    /**
     * 获取订单表的扩展字段信息
     *
     * @param stageOrderNo 订单号，用于唯一标识一个分期订单
     * @return 订单扩展字段信息对象
     */
    private OrderExtendBo queryOrderExtendBo(String stageOrderNo) {
        // 根据订单号获取包含大字段的分期订单信息
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        // 将订单扩展字段的 JSON 字符串解析为 OrderExtendBo 对象
        return JSONObject.parseObject(stageOrder.getExtend(), OrderExtendBo.class);
    }

    /**
     * 事务性方法，将订单状态更新为成功状态
     *
     * @param lendForm    放款请求表单，包含放款相关的基本信息
     * @param lendTransBo 放款业务流上下文对象，包含放款处理过程中的参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderToSuc(LendForm lendForm, LendTransBo lendTransBo) {
        // 从放款业务流上下文中获取放款结果
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        // 构建放款成功更新对象
        LendSuccessUpdateBo updateBo = LendSuccessUpdateBo.builder()
                .bizSerial(lendForm.getBizSerial()).orderNo(lendForm.getStageOrderNo())
                .uid(lendForm.getUid()).bank(lendForm.getBank())
                // 如果返回的资产 ID 不为空，取返回值，否则取上游值
                .assetId(lendForm.getAssetId())
                .loanNo(lendTransBo.getLendProcess().getLoanNo())
                .amount(lendForm.getAmount())
                .merchDate(lendResult.getApplyDate())
                .build();
        // 更新放款成功信息到日志中
        lendLogService.updateSuccessLendInfo(updateBo, lendTransBo, lendForm);
        // 插入子借据信息
        insertSubLoanReceipt(lendForm, lendTransBo.getLendProcess());
        insertLeadBankLendTransLog(lendForm, lendTransBo.getLendProcess());
        // 同步放款后的额度信息
        creditChangeService.syncCreditLimitByLend(updateBo);
    }

    /**
     * 记录两套子借据信息到数据库
     *
     * @param lendForm         放款请求参数，包含放款业务的基本信息
     * @param lendProcessParam 放款结果，包含子借据列表信息
     */
    private void insertSubLoanReceipt(LendForm lendForm, LendProcessParam lendProcessParam) {
        // 从放款处理参数中获取放款结果
        QuotaHandleResult lendResult = lendProcessParam.getLendResult();
        // 获取放款结果中的子借据信息列表
        List<SubLoanReceiptBo> subLoanReceiptBoList = lendResult.getSubLoanReceiptBoList();
        // 根据订单号获取包含大字段的分期订单信息
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(lendForm.getStageOrderNo());
        // 将订单扩展字段的 JSON 字符串解析为 OrderExtendBo 对象
        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(order.getId(), order.getExtend());
        // 用于存储子借据对象的列表
        List<SubLoanReceipt> subLoanReceiptList = new ArrayList<>();
        // 遍历子借据信息列表，构建子借据对象
        subLoanReceiptBoList.forEach(subLoanReceiptInfo -> {
            // 创建一个新的子借据对象
            SubLoanReceipt subLoanReceipt = new SubLoanReceipt();
            // 设置子借据关联的订单 ID
            subLoanReceipt.setOrderId(Long.valueOf(order.getId()));
            // 设置子借据关联的订单号
            subLoanReceipt.setStageOrderNo(order.getStageOrderNo());
            // 设置子借据关联的主借据号
            subLoanReceipt.setMasterLoanReceiptNo(order.getLoanReceiptNo());
            // 设置子借据号
            subLoanReceipt.setSubLoanReceiptNo(subLoanReceiptInfo.getSubLoanReceiptNo());
            // 设置总借款金额
            subLoanReceipt.setTotalLoanAmount(order.getAmount());
            // 设置子资金方实际借款金额
            subLoanReceipt.setSubFundLoanAmount(subLoanReceiptInfo.getSubLoanActualLoanAmount());
            // 设置总分期数
            subLoanReceipt.setTotalStage(order.getTotalStage());
            // 设置用户 ID
            subLoanReceipt.setUid(order.getUid());
            // 设置还呗状态
            subLoanReceipt.setHbStatus(order.getHbStatus());
            // 设置资方状态
            subLoanReceipt.setFundStatus(order.getFundStatus());
            // 设置借款流水号
            subLoanReceipt.setLoanSerial(order.getTransSerial());
            // 设置业务日期
            subLoanReceipt.setBizDate(order.getBizDate());
            // 设置资金方
            subLoanReceipt.setFund(order.getFund());
            // 设置资产 ID
            subLoanReceipt.setAssetId(order.getAssetId());
            // 设置利率
            subLoanReceipt.setInterestRate(order.getInterestRate());
            // 设置担保费切点
            subLoanReceipt.setGuaranteeFeePointcut(order.getGuaranteeFeePointcut());
            // 判断当前子借据的子资产 ID 是否与牵头行的子资产 ID 相同
            if (lendProcessParam.getLeadBankBo().getSubAssetId().equals(subLoanReceiptInfo.getSubAssetId())) {
                // 若相同，设置为牵头行的利率
                subLoanReceipt.setSubFundInterestRate(orderExtendBo.getLeadBankInterestRate());
                // 设置为牵头行的授信申请号
                subLoanReceipt.setCreditApplyNo(lendProcessParam.getLeadBankBo().getCreditApplyNo());
                // 设置为牵头行的子资金方
                subLoanReceipt.setSubFund(lendProcessParam.getLeadBankBo().getSubFund());
                // 设置为牵头行的子资产 ID
                subLoanReceipt.setSubAssetId(lendProcessParam.getLeadBankBo().getSubAssetId());
                // 是否牵头行
                subLoanReceipt.setIsLeadBank(true);
                // 设置子订单号
                subLoanReceipt.setSubStageOrderNo(order.getStageOrderNo() + "01");
            } else {
                // 若不同，设置为联合行的利率
                subLoanReceipt.setSubFundInterestRate(orderExtendBo.getJointBankInterestRate());
                // 设置为订单的授信申请号
                subLoanReceipt.setCreditApplyNo(order.getCreditApplyNo());
                // 设置为联合行的子资金方
                subLoanReceipt.setSubFund(lendProcessParam.getJointBankBo().getSubFund());
                // 设置为联合行的子资产 ID
                subLoanReceipt.setSubAssetId(lendProcessParam.getJointBankBo().getSubAssetId());
                // 是否牵头行
                subLoanReceipt.setIsLeadBank(false);
                // 设置子订单号
                subLoanReceipt.setSubStageOrderNo(order.getStageOrderNo() + "02");
            }
            // 设置借款比例
            subLoanReceipt.setLoanRatio(subLoanReceiptInfo.getLoanRatio());
            // 设置担保模式
            subLoanReceipt.setGuaranteeModel(order.getGuaranteeModel());
            // 设置业务流水号
            subLoanReceipt.setBizSerial(order.getBizSerial());
            // 将构建好的子借据对象添加到列表中
            subLoanReceiptList.add(subLoanReceipt);
        });

        // 批量插入子借据信息到数据库
        subLoanReceiptService.batchInsert(subLoanReceiptList);
    }

    public void updateFundStatus2PayOff(StageOrder stageOrder) {
        SubLoanReceipt subLoanReceipt = new SubLoanReceipt();
        subLoanReceipt.setFundStatus(stageOrder.getFundStatus());
        subLoanReceipt.setSettleTime(stageOrder.getSettleUpAt());
        subLoanReceiptService.updateSubLoanReceipt2PayOff(subLoanReceipt, stageOrder.getFund(), stageOrder.getStageOrderNo());
    }

    public void updateHbStatus2PayOff(StageOrder stageOrder) {
        SubLoanReceipt subLoanReceipt = new SubLoanReceipt();
        subLoanReceipt.setHbStatus(stageOrder.getHbStatus());
        subLoanReceiptService.updateSubLoanReceipt2PayOff(subLoanReceipt, stageOrder.getFund(), stageOrder.getStageOrderNo());
    }
}
