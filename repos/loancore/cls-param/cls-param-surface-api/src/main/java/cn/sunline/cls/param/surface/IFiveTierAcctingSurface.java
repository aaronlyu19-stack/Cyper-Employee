package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.enums.FiveTier;
import cn.sunline.cls.param.surface.api.protocol.item.FiveTierAcctingItem;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 减值计提服务接口
 * 
 * @author huangzewen 13051121985 2017年9月12日 下午17点38分
 */
public interface IFiveTierAcctingSurface {

	/**
	 * 查询减值计提
	 * 
	 * @author huangzewen 13051121985 2017年9月12日 下午17点38分
	 * @return
	 */
	Map<FiveTier,BigDecimal> getFiveTierAccting() throws Exception;

	/**
	 * 保存和更新减值计提
	 * 
	 * @author huangzewen 13051121985 2017年9月12日 下午17点38分
	 * @param fiveTierAcctingItem
	 */
	String edit(FiveTierAcctingItem item) throws Exception;

}
