package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;
import java.util.Map;

/**
 * 减息计提
 * 
 * @author huangzewen
 */
public class FiveTierAcctingItem implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 减值准备金计提比例
	 */
	private Map<String, String> fiveTierAcctingRateMap;

	public Map<String, String> getFiveTierAcctingRateMap() {
		return fiveTierAcctingRateMap;
	}

	public void setFiveTierAcctingRateMap(Map<String, String> fiveTierAcctingRateMap) {
		this.fiveTierAcctingRateMap = fiveTierAcctingRateMap;
	}

}
