package cn.sunline.cls.param.def;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

import java.io.Serializable;
import java.util.Date;

/**
 * 对客账单日、还款日规则参数配置
 *
 * @author tzx
 */

public class BillingDate implements Serializable, Comparable<BillingDate> {

    /**
     * uid首位
     */
    @PropertyInfo(name = "uid首位", length = 1)
    public String uidInitials;

    /**
     * 账单日
     */
    @PropertyInfo(name = "账单日", length = 2)
    public Integer billingDate;

    /**
     * 还款日
     */
    @PropertyInfo(name = "还款日", length = 2)
    public Integer repayDate;

    /**
     * 最后修改时间
     */
    @PropertyInfo(name = "最后修改时间", length = 20)
    public Date updatedAt;

    /**
     * 操作人
     */
    @PropertyInfo(name = "最后修改时间", length = 20)
    public String updatedBy;

    public String getUidInitials() {
        return uidInitials;
    }

    public void setUidInitials(String uidInitials) {
        this.uidInitials = uidInitials;
    }

    public Integer getBillingDate() {
        return billingDate;
    }

    public void setBillingDate(Integer billingDate) {
        this.billingDate = billingDate;
    }

    public Integer getRepayDate() {
        return repayDate;
    }

    public void setRepayDate(Integer repayDate) {
        this.repayDate = repayDate;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    @Override
    public int compareTo(BillingDate o) {
        return 0;
    }

}
