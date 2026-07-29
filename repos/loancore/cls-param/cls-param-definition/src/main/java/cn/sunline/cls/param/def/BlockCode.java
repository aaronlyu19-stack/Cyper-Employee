package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 锁定码
 *
 * @author yuyang
 */

public class BlockCode implements Serializable, Comparable<BlockCode> {

    private static final long serialVersionUID = -3818569089586024894L;

    /**
     * 0-9 : age A-Z
     */
    @PropertyInfo(name = "锁定码", length = 1)
    public String blockCode;

    /**
     * 描述
     */
    @PropertyInfo(name = "描述", length = 40)
    public String description;

    /**
     * 优先级
     */
    @PropertyInfo(name = "优先级", length = 3)
    public Integer priority;

    /**
     * 提款许可标识
     */
    @PropertyInfo(name = "提款许可标识", length = 1)
    public Indicator isWithdraw;

    /**
     * 贷款终止
     */
    @PropertyInfo(name = "贷款终止", length = 1)
    public Indicator isTerminal;

    /**
     * 利息累计
     */
    @PropertyInfo(name = "利息累计", length = 1)
    public Indicator isInterestAcru;

    /**
     * 罚息累计
     */
    @PropertyInfo(name = "罚息累计", length = 1)
    public Indicator isPenatlyAcru;

    /**
     * 挪用罚息累计
     */
    @PropertyInfo(name = "挪用罚息累计", length = 1)
    public Indicator isPenatlyPurposeAcru;

    /**
     * 复利累计
     */
    @PropertyInfo(name = "复利累计", length = 1)
    public Indicator isCompoundAcru;

    /**
     * 免除利息
     */
    @PropertyInfo(name = "免除利息", length = 1)
    public Indicator isInterestWaive;

    /**
     * 免除罚息
     */
    @PropertyInfo(name = "免除罚息", length = 1)
    public Indicator isPenaltyWaive;

    /**
     * 免除挪用罚息
     */
    @PropertyInfo(name = "免除挪用罚息", length = 1)
    public Indicator isPenaltyPurposeWaive;

    /**
     * 免除复利
     */
    @PropertyInfo(name = "免除复利", length = 1)
    public Indicator isCompoundWaive;

    /**
     * 免除服务费
     */
    @PropertyInfo(name = "免除服务费", length = 1)
    public Indicator isServiceFeeWaive;

    /**
     * 免除罚金
     */
    @PropertyInfo(name = "免除罚金", length = 1)
    public Indicator isMulctFeeWaive;

    /**
     * 免除滞纳金
     */
    @PropertyInfo(name = "免除滞纳金", length = 1)
    public Indicator isLateFeeWaive;

    /**
     * 进行催收
     */
    @PropertyInfo(name = "进行催收", length = 1)
    public Indicator isCollection;

    /**
     * 输出账单
     */
    @PropertyInfo(name = "输出账单", length = 1)
    public Indicator stmtInd;


    public String getBlockCode() {
        return blockCode;
    }

    public void setBlockCode(String blockCode) {
        this.blockCode = blockCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Indicator getIsWithdraw() {
        return isWithdraw;
    }

    public void setIsWithdraw(Indicator isWithdraw) {
        this.isWithdraw = isWithdraw;
    }

    public Indicator getIsTerminal() {
        return isTerminal;
    }

    public void setIsTerminal(Indicator isTerminal) {
        this.isTerminal = isTerminal;
    }

    public Indicator getIsInterestAcru() {
        return isInterestAcru;
    }

    public void setIsInterestAcru(Indicator isInterestAcru) {
        this.isInterestAcru = isInterestAcru;
    }

    public Indicator getIsPenatlyAcru() {
        return isPenatlyAcru;
    }

    public void setIsPenatlyAcru(Indicator isPenatlyAcru) {
        this.isPenatlyAcru = isPenatlyAcru;
    }

    public Indicator getIsPenatlyPurposeAcru() {
        return isPenatlyPurposeAcru;
    }

    public void setIsPenatlyPurposeAcru(Indicator isPenatlyPurposeAcru) {
        this.isPenatlyPurposeAcru = isPenatlyPurposeAcru;
    }

    public Indicator getIsCompoundAcru() {
        return isCompoundAcru;
    }

    public void setIsCompoundAcru(Indicator isCompoundAcru) {
        this.isCompoundAcru = isCompoundAcru;
    }

    public Indicator getIsInterestWaive() {
        return isInterestWaive;
    }

    public void setIsInterestWaive(Indicator isInterestWaive) {
        this.isInterestWaive = isInterestWaive;
    }

    public Indicator getIsPenaltyWaive() {
        return isPenaltyWaive;
    }

    public void setIsPenaltyWaive(Indicator isPenaltyWaive) {
        this.isPenaltyWaive = isPenaltyWaive;
    }

    public Indicator getIsPenaltyPurposeWaive() {
        return isPenaltyPurposeWaive;
    }

    public void setIsPenaltyPurposeWaive(Indicator isPenaltyPurposeWaive) {
        this.isPenaltyPurposeWaive = isPenaltyPurposeWaive;
    }

    public Indicator getIsCompoundWaive() {
        return isCompoundWaive;
    }

    public void setIsCompoundWaive(Indicator isCompoundWaive) {
        this.isCompoundWaive = isCompoundWaive;
    }

    public Indicator getIsServiceFeeWaive() {
        return isServiceFeeWaive;
    }

    public void setIsServiceFeeWaive(Indicator isServiceFeeWaive) {
        this.isServiceFeeWaive = isServiceFeeWaive;
    }

    public Indicator getIsMulctFeeWaive() {
        return isMulctFeeWaive;
    }

    public void setIsMulctFeeWaive(Indicator isMulctFeeWaive) {
        this.isMulctFeeWaive = isMulctFeeWaive;
    }

    public Indicator getIsLateFeeWaive() {
        return isLateFeeWaive;
    }

    public void setIsLateFeeWaive(Indicator isLateFeeWaive) {
        this.isLateFeeWaive = isLateFeeWaive;
    }

    public Indicator getIsCollection() {
        return isCollection;
    }

    public void setIsCollection(Indicator isCollection) {
        this.isCollection = isCollection;
    }

    public Indicator getStmtInd() {
        return stmtInd;
    }

    public void setStmtInd(Indicator stmtInd) {
        this.stmtInd = stmtInd;
    }

    @Override
    public int compareTo(BlockCode o) {
        Integer leftPriority = null;
        Integer rightPriority = null;

        if (priority == null) {
            leftPriority = 0;
        } else {
            leftPriority = priority;
        }

        if (o.priority == null) {
            rightPriority = 0;
        } else {
            rightPriority = o.priority;
        }

        return leftPriority.compareTo(rightPriority);
    }





}
