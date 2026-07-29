package cn.caijiajia.accountingoperation.bo.abs;

import lombok.Data;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/28 20:22
 */

@Data
public class ABSRebackInfo {
    private String DATAINPUTTIME;
    private String PROJ_ID;
    private String BATCHNO;
    private String LOANORGNO;
    private String SERIALNO;
    private String THIRDPAYORGNAME;
    private String THIRDPAYORGSERIANO;
    private String PERIODNO;
    private String CORPBURBACKAMOUNT = "0";
    private String FINEBUYBACKAMOUNT = "0";
    private String BUYBACKAMOUNT = "0";
    private String BUYBACKTYPE;
    private String BUYBACKDATE;
}