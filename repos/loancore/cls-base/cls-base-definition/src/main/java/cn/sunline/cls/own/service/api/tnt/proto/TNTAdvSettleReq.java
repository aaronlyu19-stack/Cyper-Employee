/**
 * 
 */
package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.own.service.api.tfc.WaiveAble;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0 
 */
public class TNTAdvSettleReq extends AdvanceTrialReq implements WaiveAble{
	private static final long serialVersionUID = 4496869732467439830L;
	/**
	 * 减免息费Map
	 */
	@JsonProperty
	private Map<String, BigDecimal> waivedMap;

	@Autowired
	public Map<String, BigDecimal> getWaivedMap() {
		return waivedMap;
	}

	public void setWaivedMap(Map<String, BigDecimal> waivedMap) {
		this.waivedMap = waivedMap;
	}
}
