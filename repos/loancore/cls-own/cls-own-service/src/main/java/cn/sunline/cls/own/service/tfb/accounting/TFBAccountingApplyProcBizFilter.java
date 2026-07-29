package cn.sunline.cls.own.service.tfb.accounting;

import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.ClsCollectionUtil;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyResp;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 账务申请锁单 业务处理
 *
 * @author wangtaotao
 */
public class TFBAccountingApplyProcBizFilter extends AbstractProcessFilter<ClsTxnContext<AccountingApplyReq, AccountingApplyResp>> {


    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private SystemStatusService globalManagementService;
    @Autowired
    private TermManager termManager;
    @Autowired
    private RClsOrder rClsOrder;

    @Override
    public ExecuteStatus process(ClsTxnContext<AccountingApplyReq, AccountingApplyResp> context) {
        final AccountingApplyReq reqInfo = context.getReqInfo();
        final AccountingApplyResp respInfo = context.getRespInfo();

        // 加载订单信息
        final List<String> orderNoList = reqInfo.getOrderNoList();
        final List<ClsLoan> loanList = loanInquirer.findLoanByBillNos(orderNoList);
        if (CollectionUtils.isEmpty(loanList)) {
            RespCode.E_001.exception("订单号存在非法参数");
        }
        // 订单状态校验
        this.checkOrderStatus(loanList);
        // 订单标签校验
        this.checkOrderSold(orderNoList);
        final Map<String, ClsLoan> loanMap = ClsCollectionUtil.toMap(loanList, ClsLoan::getBillNo, loan -> loan);

        Date processDate = globalManagementService.getSystemStatus().getBizDateTime();
        for (String orderNo : orderNoList) {
            final ClsLoan loan = MapUtil.getOptional(orderNo, loanMap).orElseThrow(() -> new ProcessException("账务锁单异常 订单数据不存在 {}" + orderNo));
            // 账务锁单
            rClsOrder.save(this.buildClsOrder(reqInfo.getBizSerial(), processDate, loan));
            // 停息停费
            termManager.suspensionFee(orderNo);
        }
        respInfo.setRespCode(RespCode.S_000.name());
        respInfo.setRespDesc(RespCode.S_000.getDesc() + "[账务锁单]");
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 构建交易流水
     *
     * @param bizSerial
     * @param processDate
     * @param clsLoan
     * @return
     */
    private ClsOrder buildClsOrder(String bizSerial, Date processDate, ClsLoan clsLoan) {
        ClsOrder order = new ClsOrder();
        order.setOrg(KC.threadLocal.getCurrentOrg());
        order.setOrderId(SimpleUUIDUtils.generator());
        order.setCustId(clsLoan.getUid());
        order.setLoanAcctNo(clsLoan.getLoanAcctNo());
        order.setProductCd(clsLoan.getProductCd());
        order.setOrderType(OrderType.ACCOUNTING_LOCK);
        order.setOrderAmt(clsLoan.getUnpaidAmt());
        order.setDealAmt(BigDecimal.ZERO);
        order.setOrderStatus(OrderStatus.J);
        order.setClearStatus(ClearStatus.U);
        order.setPostingFlag(PostingFlag.FFF);
        order.setSetupDate(processDate);
        order.setSendTime(processDate);
        order.setRespTime(processDate);
        order.setPostDate(null);
        order.setIsOnline(Indicator.Y);
        order.setOrigOrderId(bizSerial);
        order.setUid(clsLoan.getUid());
        order.setBillNo(clsLoan.getBillNo());
        return order;
    }

    /**
     * 订单标签校验: 非预出让和出让
     *
     * @param orderNoList 订单号列表
     */
    private void checkOrderSold(List<String> orderNoList) {
        final List<ClsLoanTag> loanTags = loanInquirer.findClsLoanTags(orderNoList);
        if (CollectionUtils.isNotEmpty(loanTags)) {
            final List<String> soldOrders = loanTags.stream().filter(tag -> TagType.PRE_SOLD.name().equals(tag.getProcessTagType()) || TagType.SOLD.name().equals(tag.getHandleTagType()))
                    .map(ClsLoanTag::getBillNo).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(soldOrders)) {
                final String soldOrder = soldOrders.toString();
                RespCode.E_001.exception("存在出让订单:" + soldOrder);
            }
        }
    }

    /**
     * 订单状态校验:非终态
     *
     * @param loanList 订单号列表
     */
    private void checkOrderStatus(List<ClsLoan> loanList) {
        final List<String> settleOrders = loanList.stream().filter(loan -> loan.getLoanStatus().isEnd()).map(ClsLoan::getBillNo).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(settleOrders)) {
            final String settleOrder = settleOrders.toString();
            RespCode.E_001.exception("存在终态订单:" + settleOrder);
        }
    }

}

