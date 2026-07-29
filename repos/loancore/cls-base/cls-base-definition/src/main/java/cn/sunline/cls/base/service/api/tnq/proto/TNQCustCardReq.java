package cn.sunline.cls.base.service.api.tnq.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.yer.dictionary.enums.CertType;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 银行卡信息查询接口 请求体
 *
 * @author chenpengyu 13526652680
 *         2017年3月28日 上午10:52:34
 */
public class TNQCustCardReq extends ReqInfo {
    private static final long serialVersionUID = 1L;

    /**
     * 客户编号
     */
	@JsonProperty
    private String custId;

    /**
     * 合同号
     */
	@JsonProperty
    private String contrNo;

    /**
     * 证件类型
     */
	@JsonProperty
    private CertType certType;

    /**
     * 证件号码
     */
	@JsonProperty
    private String certNo;

    public String getCustId() {
        return custId;
    }

    public void setCustId(String custId) {
        this.custId = custId;
    }

    public CertType getCertType() {
        return certType;
    }

    public void setCertType(CertType certType) {
        this.certType = certType;
    }

    public String getCertNo() {
        return certNo;
    }

    public void setCertNo(String certNo) {
        this.certNo = certNo;
    }

    public String getContrNo() {
        return contrNo;
    }

    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
    }
}
