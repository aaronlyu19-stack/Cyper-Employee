package cn.sunline.cls.param.def;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

import java.io.Serializable;
import java.util.List;

/**
 * 综合费用
 * 
 * @author tzx
 */
public class OmnibusFeeConfplus implements Serializable {
	private static final long serialVersionUID = -9173329801729058383L;
	
	/**
	 * 综合费用代码
	 */
	@PropertyInfo(name="综合费用代码", length=15)
	public String omnibusFeeCd;
	
	/**
	 * 子产品代码
	 */
	@PropertyInfo(name = "子产品代码", length = 12)
	public String subProductCd;
	
	/**
	 * 费用详情列表
	 */
	@PropertyInfo(name="费用详情列表", length=1)
	public List<OmnibusFeeDetailsConfplus> omnibusFeeDetailsListConfplus;

	public String getOmnibusFeeCd() {
		return omnibusFeeCd;
	}

	public void setOmnibusFeeCd(String omnibusFeeCd) {
		this.omnibusFeeCd = omnibusFeeCd;
	}

	public String getSubProductCd() {
		return subProductCd;
	}

	public void setSubProductCd(String subProductCd) {
		this.subProductCd = subProductCd;
	}

	public List<OmnibusFeeDetailsConfplus> getOmnibusFeeDetailsListConfplus() {
		return omnibusFeeDetailsListConfplus;
	}

	public void setOmnibusFeeDetailsListConfplus(List<OmnibusFeeDetailsConfplus> omnibusFeeDetailsListConfplus) {
		this.omnibusFeeDetailsListConfplus = omnibusFeeDetailsListConfplus;
	}

}
