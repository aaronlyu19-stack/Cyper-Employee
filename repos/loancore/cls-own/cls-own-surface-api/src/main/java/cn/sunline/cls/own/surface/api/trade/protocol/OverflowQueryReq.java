/**
 * Project Name:cls-surface-api <br/>
 * File Name:OverflowQueryReq.java <br/>
 * Package Name:cn.sunline.cls.own.surface.api.trade.protocol <br/>
 * Date:2017年3月13日上午11:15:41 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved.
 * 
 */
package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;

/**
 * <p>
 * TODO 完善类描述：溢缴款转出查询请求体
 * </p>
 * 
 * @version 1.0 2017年3月13日 yangwq 修改内容:初版
 */

public class OverflowQueryReq implements Serializable {
    private static final long serialVersionUID = 1L;

    private String contrNo;
    private String custName;
    private String certNo;
    private String phone;
    private String qBillNo;
    
    public String getContrNo() {
        return contrNo;
    }

    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getCertNo() {
        return certNo;
    }

    public void setCertNo(String certNo) {
        this.certNo = certNo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

	public String getqBillNo() {
		return qBillNo;
	}

	public void setqBillNo(String qBillNo) {
		this.qBillNo = qBillNo;
	}
    
}
