package cn.caijiajia.fundcore.bo.operationlog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 操作日志查询入参
 * @author zengxiaojie
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OperationLogReq {

    private String bizType;

    private String uid;

    private String bizSerial;

    private String assetId;

    private String fund;

    private List<String> afterValues;

    private Date lessThanOperationDate;

    private Date greaterThanOperationDate;

    public String getBizType() {
        return bizType;
    }

    public void setBizType(String bizType) {
        this.bizType = bizType;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public String getFund() {
        return fund;
    }

    public void setFund(String fund) {
        this.fund = fund;
    }

    public List<String> getAfterValues() {
        return afterValues;
    }

    public void setAfterValues(List<String> afterValues) {
        this.afterValues = afterValues;
    }
}
