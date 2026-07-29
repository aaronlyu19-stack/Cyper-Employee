package cn.sunline.cls.base.facility.attach;

import java.math.BigDecimal;
import java.util.Map;

import com.google.common.collect.Maps;

/**
 * 减免Item
 * @author liruilin
 *
 */
public class WaiveItem {
	/**
	 * 减免成分 金额map
	 */
	private Map<String, BigDecimal> waivedMap;

	public Map<String, BigDecimal> getWaivedMap() {
		return waivedMap;
	}
	public void setWaivedMap(Map<String, BigDecimal> waivedMap) {
		this.waivedMap = waivedMap;
	}
	
	public static WaiveItem getInstance(Map<String, BigDecimal> waivedMap){
		WaiveItem item = new WaiveItem();
		item.waivedMap = waivedMap;
		return item;
	}
	
	public void addWaiveEntry(String bnp, BigDecimal waiveAmt){
		if(waivedMap == null){
			waivedMap = Maps.newHashMap();
		}
		waivedMap.put(bnp, waiveAmt);
	}
}
