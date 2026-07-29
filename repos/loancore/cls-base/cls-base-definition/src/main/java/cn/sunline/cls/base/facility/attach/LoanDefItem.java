package cn.sunline.cls.base.facility.attach;

import java.math.BigDecimal;
import java.util.Map;

public class LoanDefItem {

	/**
	 * 分期还本 本金分配列表
	 */
	private Map<Integer, BigDecimal> cyclePrinRateMap;
	
	public Map<Integer, BigDecimal> getCyclePrinRateMap() {
		return cyclePrinRateMap;
	}

	public void setCyclePrinRateMap(Map<Integer, BigDecimal> cyclePrinRateMap) {
		this.cyclePrinRateMap = cyclePrinRateMap;
	}
}
