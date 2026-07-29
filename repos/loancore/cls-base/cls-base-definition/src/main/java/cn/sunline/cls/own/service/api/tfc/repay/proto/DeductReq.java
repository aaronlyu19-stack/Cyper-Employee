package cn.sunline.cls.own.service.api.tfc.repay.proto;

import java.math.BigDecimal;
import java.util.Map;

import cn.sunline.cls.own.service.api.tfc.WaiveAble;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 系统划扣req
 * @author liruilin
 *
 */
public class DeductReq extends RepayReq implements WaiveAble{
	private static final long serialVersionUID = -609355799401940148L;
	
	/**
	 * 减免息费Map
	 */
	@JsonProperty
	private Map<String, BigDecimal> waivedMap;

	@Override
	public Map<String, BigDecimal> getWaivedMap() {
		return waivedMap;
	}

	public void setWaivedMap(Map<String, BigDecimal> waivedMap) {
		this.waivedMap = waivedMap;
	}
	
}
