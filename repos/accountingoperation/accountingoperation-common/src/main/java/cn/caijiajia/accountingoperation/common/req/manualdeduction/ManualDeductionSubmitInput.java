package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-08-13 17:46
 **/
@Getter
@Setter
public class ManualDeductionSubmitInput{
    private ManualDeductionSubmitReq manualDeductionSubmitReq;

    private boolean isBatch;

    /**
     * 批次号，贷后的批量数据过来的才有批次号
     */
    private String batchNo;

    /**
     * 批次的主键id, 用于区分当前处理的哪条数据
     */
    private Long batchId;

    /**
     * 发起方入口	O系统、Ares
     */
    private String entrance;

    private String deductNo;


    private SplitFactBo splitFactBo;

    public String getBizserial() {
        return bizserial;
    }

    public void setBizserial(String bizserial) {
        this.bizserial = bizserial;
    }

    private String bizserial;

    public boolean isBatch() {
        return isBatch;
    }

    public void setBatch(boolean batch) {
        isBatch = batch;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public ManualDeductionSubmitReq getManualDeductionSubmitReq() {
        return manualDeductionSubmitReq;
    }

    public void setManualDeductionSubmitReq(ManualDeductionSubmitReq manualDeductionSubmitReq) {
        this.manualDeductionSubmitReq = manualDeductionSubmitReq;
    }

    public Long getBatchId() {
        return batchId;
    }

    public void setBatchId(Long batchId) {
        this.batchId = batchId;
    }

    public String getEntrance() {
        return entrance;
    }

    public void setEntrance(String entrance) {
        this.entrance = entrance;
    }

    public String getDeductNo() {
        return deductNo;
    }

    public void setDeductNo(String deductNo) {
        this.deductNo = deductNo;
    }
}
