package cn.sunline.cls.own.service.tnm.datafix;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tnm.proto.*;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcOperations;
import java.util.List;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2023-05-06 19:11
 **/
public class AutoFillClsOrderProcBizFilter extends AbstractProcessFilter<ClsTxnContext<AutoFillClsOrderReq, AutoFillClsOrderResp>> {

    @Autowired
    private JdbcOperations jdbcTemplate;

    @Override
    public ExecuteStatus process(ClsTxnContext<AutoFillClsOrderReq, AutoFillClsOrderResp> context) {
        AutoFillClsOrderResp resp = context.getRespInfo();
        List<ClsOrderBo> clsOrderBos = context.getClsOrderBos();

        clsOrderBos.forEach(clsOrder -> {
            Object[] args = new Object[]{clsOrder.getId(),
                    clsOrder.getOrg(),
                    clsOrder.getOrderId(),
                    clsOrder.getCustId(),
                    clsOrder.getUid(),
                    clsOrder.getProductCd(),
                    clsOrder.getLoanAcctNo(),
                    clsOrder.getBillNo(),
                    clsOrder.getStmtNo(),
                    clsOrder.getPayOrgCd(),
                    clsOrder.getPayChannel(),
                    clsOrder.getOrderType(),
                    clsOrder.getOrderBrief(),
                    clsOrder.getOrderAmt(),
                    clsOrder.getOrderStatus(),
                    clsOrder.getDealAmt(),
                    StringUtils.isBlank(clsOrder.getDealTime())?clsOrder.getUpdatedAt():clsOrder.getDealTime(),
                    StringUtils.isBlank(clsOrder.getSetupDate())?clsOrder.getUpdatedAt():clsOrder.getSetupDate(),
                    StringUtils.isBlank(clsOrder.getPostDate())?clsOrder.getUpdatedAt():clsOrder.getPostDate(),
                    clsOrder.getPostingFlag(),
                    clsOrder.getRespCode(),
                    clsOrder.getRespMemo(),
                    clsOrder.getExRespCode(),
                    clsOrder.getExRespMemo(),
                    StringUtils.isBlank(clsOrder.getSendTime())?clsOrder.getUpdatedAt():clsOrder.getSendTime(),
                    StringUtils.isBlank(clsOrder.getRespTime())?clsOrder.getUpdatedAt():clsOrder.getRespTime(),
                    StringUtils.isBlank(clsOrder.getClearDate())?clsOrder.getUpdatedAt():clsOrder.getClearDate(),
                    clsOrder.getClearStatus(),
                    clsOrder.getClearMemo(),
                    clsOrder.getIsOnline(),
                    clsOrder.getInstrType(),
                    clsOrder.getPayFlag(),
                    clsOrder.getTerminalType(),
                    clsOrder.getExSystem(),
                    clsOrder.getOrigOrderId(),
                    clsOrder.getCoupInfo(),
                    clsOrder.getRepayInfo(),
                    clsOrder.getExtBizOrderId(),
                    clsOrder.getExtOrderType(),
                    clsOrder.getLoanTerm(),
                    clsOrder.getBusinessType(),
                    clsOrder.getGuaranteeFee(),
                    clsOrder.getWorkOrderType(),
                    clsOrder.getChannel(),
                    clsOrder.getLockTermDetails(),
                    clsOrder.getCreatedAt(),
                    clsOrder.getCreatedBy(),
                    clsOrder.getUpdatedAt(),
                    clsOrder.getUpdatedBy(),
                    clsOrder.getJpaVersion()};

            jdbcTemplate.update("INSERT INTO cls_order\n" +
                    "(id, org, order_id, cust_id, uid, product_cd, loan_acct_no, bill_no, stmt_no, pay_org_cd, pay_channel, order_type, order_brief, order_amt, order_status, deal_amt, deal_time, setup_date, post_date, posting_flag, resp_code, resp_memo, ex_resp_code, ex_resp_memo, send_time, resp_time, clear_date, clear_status, clear_memo, is_online, instr_type, pay_flag, terminal_type, ex_system, orig_order_id, coup_info, repay_info, ext_biz_order_id, ext_order_type, loan_term, business_type, guarantee_fee, work_order_type, channel, lock_term_details, created_at, created_by, updated_at, updated_by, jpa_version)\n" +
                    "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", args);

        });
        resp.setRespCode(RespCode.S_000.name());
        return ExecuteStatus.CONTINUE;
    }
}
