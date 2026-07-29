package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

public class MulctFeeDefItem implements Serializable{

    private static final long serialVersionUID = -2189458840928868008L;
    
    /**
     * 罚金费率
     */
    @PropertyInfo(name="罚金费率", length=6, precision=4)
    public BigDecimal mulctFeeRate;
    
    /**
     * 罚金附加费
     */
    @PropertyInfo(name="罚金附加费", length=15, precision=2)
    public BigDecimal mulctFeeVal;
    
    private String overdueDays;

    
    public BigDecimal getMulctFeeRate() {
        return mulctFeeRate;
    }

    
    public void setMulctFeeRate(BigDecimal mulctFeeRate) {
        this.mulctFeeRate = mulctFeeRate;
    }

    
    public BigDecimal getMulctFeeVal() {
        return mulctFeeVal;
    }

    
    public void setMulctFeeVal(BigDecimal mulctFeeVal) {
        this.mulctFeeVal = mulctFeeVal;
    }

    
    public String getOverdueDays() {
        return overdueDays;
    }

    
    public void setOverdueDays(String overdueDays) {
        this.overdueDays = overdueDays;
    }
    
    
    

}
