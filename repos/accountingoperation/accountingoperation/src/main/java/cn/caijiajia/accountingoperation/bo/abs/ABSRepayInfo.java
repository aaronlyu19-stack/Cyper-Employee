package cn.caijiajia.accountingoperation.bo.abs;

import lombok.Data;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/28 20:20
 */

@Data
public class ABSRepayInfo {
    private String DATAINPUTTIME;
    private String RESERIALNO;
    private String PROJ_ID;
    private String BATCHNO;
    private String SERIALNO;
    private String LOANORGNO;
    private String PERIODNO;
    private String THIRDPAYORGNAME;
    private String THIRDPAYORGSERIANO;
    private String REPAYDATE;
    private String REPAYMEANS;
    private String ACCOUNTNO;
    private String REALPRINCIPAL = "0";
    private String REALINTEREST = "0";
    private String ACTUALSERVICE = "0";
    private String ACTUALPDG = "0";
    private String REALPENALTY = "0" ;
    private String REALPENALSUM = "0";
    private String ACTUALOTHERFEE1 = "0";
    private String ACTUALOTHERFEE2 = "0";
    private String ACTUALOTHERFEE3 = "0";
    private String REALTOTALMONEY;
    private String TRANSATIONTYPE;
    private String SETTLEDATE;
}