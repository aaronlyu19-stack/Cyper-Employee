package cn.caijiajia.accountingoperation.bo;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2021/05/20 11:21
 */
public class AssetChannelMappingBo {

    /**
     *
     */
    private String systemNo;
    /**
     * 业务类型
     */
    private String bizType;

    private String function;

    public String getSystemNo() {
        return systemNo;
    }

    public void setSystemNo(String systemNo) {
        this.systemNo = systemNo;
    }

    public String getBizType() {
        return bizType;
    }

    public void setBizType(String bizType) {
        this.bizType = bizType;
    }

    public String getFunction() {
        return function;
    }

    public void setFunction(String function) {
        this.function = function;
    }
}
