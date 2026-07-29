package cn.caijiajia.accountingoperation.constant.ABS;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/29 17:39
 */
public enum ABSFileTypeEnum {
    //
    APPLYINFO("applyinfo","applyinfo.dat","applyinfo.ok"),
    PAYSCHEDULEINFO("payscheduleinfo", "payscheduleinfo.dat", "payscheduleinfo.ok"),
    PAYBACKINFO("paybackinfo","paybackinfo.dat", "paybackinfo.ok"),
    BUYBACKINFO("buybackinfo","buybackinfo.dat", "buybackinfo.ok"),
    ;
    private String type;
    String dataName;
    String okName;


    ABSFileTypeEnum(String type, String dataName, String okName) {
        this.type = type;
        this.dataName = dataName;
        this.okName = okName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDataName() {
        return dataName;
    }

    public void setDataName(String dataName) {
        this.dataName = dataName;
    }

    public String getOkName() {
        return okName;
    }

    public void setOkName(String okName) {
        this.okName = okName;
    }}
