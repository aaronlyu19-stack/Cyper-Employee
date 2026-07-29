package cn.sunline.cls.own.facility.query.bo;

import cn.sunline.cls.infrastructure.shared.model.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 通用订单信息查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/17
 */
@Getter
@Setter
public class ClsLoanInfo {

    /**
     * 订单号
     */
    private String billNo;
    /**
     * 合同号
     */
    private String loanAcctNo;
    /**
     * 对客订单号
     */
    private String cusOrderNo;
    /**
     * 订单表
     */
    private ClsLoan clsLoan;
    /**
     * 订单表注册表
     */
    private ClsLoanReg clsLoanReg;
    /**
     * 订单定义表
     */
    private ClsLoanDef clsLoanDef;
    /**
     * 借款账户表
     */
    private ClsLoanAcct clsLoanAcct;
    /**
     * 订单标签表
     */
    private ClsLoanTag clsLoanTag;
    /**
     * 订单扩展表
     */
    private ClsLoanExt clsLoanExt;
    /**
     * 分期信息列表
     */
    private List<ClsTermInfo> clsTermInfos;

    /**
     * 来源
     */
    private Boolean isHbaseSource;

}
