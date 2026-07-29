package cn.caijiajia.hbloandeal.common.enums;

public enum BusinessType {
    BALANCE_TRANSFER("账单分期", "借款", "btPrePayInfoService", "btStageOrderService", "00000001", 7,"还信用卡"),
    CREDIT_TRANSACTION("白条", "白条支付", "ctPrePayInfoService", "ctStageOrderService", "00000010", 6,"打白条"),
    CASH("现金分期", "借现金", "cashPrePayInfoService", "cashStageOrderService", "00000100", 5, "借现金");
    //    LARGE_LOAN("现金贷", "大额借款", "cashPrePayInfoService", "cashStageOrderService", "00000100", 4, "大额借款");
    private String desp;
    private String title;
    private String prePayMethodName;
    private String stageOrderMethodName;
    private String status;
    private int statusPosition;
    private String smsTitle;

    BusinessType(String desp, String title, String prePayMethodName, String stageOrderMethodName, String status, int statusPosition,String smsTitle) {
        this.desp = desp;
        this.title = title;
        this.prePayMethodName = prePayMethodName;
        this.stageOrderMethodName = stageOrderMethodName;
        this.status = status;
        this.statusPosition = statusPosition;
        this.smsTitle = smsTitle;
    }

    public String getDesp() {
        return desp;
    }

    public void setDesp(String desp) {
        this.desp = desp;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPrePayMethodName() {
        return prePayMethodName;
    }

    public void setPrePayMethodName(String prePayMethodName) {
        this.prePayMethodName = prePayMethodName;
    }

    public String getStageOrderMethodName() {
        return stageOrderMethodName;
    }

    public void setStageOrderMethodName(String stageOrderMethodName) {
        this.stageOrderMethodName = stageOrderMethodName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getStatusPosition() {
        return statusPosition;
    }

    public String getSmsTitle() {
        return smsTitle;
    }

    public void setSmsTitle(String smsTitle) {
        this.smsTitle = smsTitle;
    }

    public void setStatusPosition(int statusPosition) {
        this.statusPosition = statusPosition;
    }

    public static BusinessType fromName(String name){
        for(BusinessType businessType : BusinessType.values()){
            if( businessType.toString().equals(name)){
                return businessType;
            }
        }
        return null;
    }
}
