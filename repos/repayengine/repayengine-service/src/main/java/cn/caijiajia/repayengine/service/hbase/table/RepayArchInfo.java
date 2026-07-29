package cn.caijiajia.repayengine.service.hbase.table;

import cn.caijiajia.hbase.starter.annotation.HbaseColumn;
import cn.caijiajia.hbase.starter.annotation.HbaseTable;
import cn.caijiajia.repayengine.repository.slaver.dto.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @description: 还款归档数据信息
 * @author: wuqingwu
 * @create: 2023/07/12 15:53
 */
@HbaseTable(name = "repay_arch_info", schema = "ossplus", uniqueFamily = "f")
@Data
public class RepayArchInfo {


    public static final String TABLE_NAME = "ossplus:repay_arch_info";
    public static final String FAMILY = "f";
    public static final String ID_COULUM = "id";
    public static final String UID_COULUM = "uid";
    public static final String CREATE_AT_COULUM = "create_at";


    @HbaseColumn(name = "repay_apply_no", family = "f")
    private String repayApplyNo;

    @HbaseColumn(name = "uid", family = "f")
    private String uid;

    @HbaseColumn(name = "id", family = "f")
    private Long id;

    @HbaseColumn(name = "create_at", family = "f")
    private Date createAt;



    /**
     * 还款申请表
     */
    @HbaseColumn(name = "repay_apply", family = "f")
    private TRepayApplySlaver repayApply;

    /**
     * 还款申请表
     */
    @HbaseColumn(name = "repay_apply_stage_plan_item", family = "f")
    private List<TRepayApplyStagePlanItemSlaver> repayApplyStagePlanItemList;

    /**
     * 还款申请表
     */
    @HbaseColumn(name = "repay_apply_pay_item", family = "f")
    private List<TRepayApplyPayItemSlaver> repayApplyPayItemList;

    /**
     * 还款申请表
     */
    @HbaseColumn(name = "deduct_bill", family = "f")
    private List<TDeductBillSlaver> deductBillList;


    /**
     * 还款申请表
     */
    @HbaseColumn(name = "repayment_bill", family = "f")
    private List<TRepaymentBillSlaver> repaymentBillList;

    /**
     * 还款申请表
     */
    @HbaseColumn(name = "repayment_pay_item", family = "f")
    private List<TRepaymentPayItemSlaver> repaymentPayItemList;

    /**
     * 还款申请表
     */
    @HbaseColumn(name = "repayment_stage_plan_item", family = "f")
    private List<TRepaymentStagePlanItemSlaver> repaymentStagePlanItemList;
}
