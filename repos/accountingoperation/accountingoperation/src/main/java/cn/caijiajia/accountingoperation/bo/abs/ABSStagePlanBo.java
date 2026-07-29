package cn.caijiajia.accountingoperation.bo.abs;

import lombok.Data;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/28 20:18
 */
@Data
public class ABSStagePlanBo {
    private String DATAINPUTTIME;
    private String PROJ_ID;
    private String BATCHNO;
    private String REPLANVERSION;
    private String SERIALNO;
    private String LOANORGNO;
    private String PERIODNO;
    private String CURRENTSTATUS;
    private String OVERDUEDAYS;
    private String REPAYDATE;
    private String SHOULDPRINCIPAL = "0";
    private String SHOULDINTEREST = "0";
    private String SHOULDSERVICEFEE = "0";
    private String SHOULDPDG = "0";
    private String SHOULDPENALSUM = "0";
    private String SHOULDPENALTY = "0";
    private String SHOULDOTHERFEE1 = "0";
    private String SHOULDOTHERFEE2 = "0";
    private String SHOULDOTHERFEE3 = "0";
    private String SHOULDTOTALMONEY = "0";
    private String ACTUALRAPAYDATE;
    private String REPAYACCOUNTNO;
    private String REALPRINCIPAL;
    private String REALINTEREST;
    private String ACTUALSERVICE;
    private String ACTUALPDG;
    private String REALPENALTY;
    private String REALPENALSUM;
    private String ACTUALOTHERFEE1;
    private String ACTUALOTHERFEE2;
    private String ACTUALOTHERFEE3;
    private String REALTOTALMONEY;
    private String SETTLEDATE;
}