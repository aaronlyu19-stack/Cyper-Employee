package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
public class LendV3AdGrayTransSwitch {
	private Map<String, RouteWay> switchConfig;

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class RouteWay {
		private boolean flag;
		private String uidStartWith;
	}
}
