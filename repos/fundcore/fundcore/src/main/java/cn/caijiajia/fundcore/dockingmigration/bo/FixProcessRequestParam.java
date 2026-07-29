package cn.caijiajia.fundcore.dockingmigration.bo;

/**
 * 修改业务流上下文参数
 * @author zengxiaojie
 */
public class FixProcessRequestParam {

    /**
     * 资方
     */
    private String bank;

    /**
     * 流水号
     */
    private String bizSerial;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 修改字段
     */
    private String fixFileType;

    /**
     * 字段值  字段值要转义2次
     */
    private String value;

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public String getFixFileType() {
        return fixFileType;
    }

    public void setFixFileType(String fixFileType) {
        this.fixFileType = fixFileType;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }
}
