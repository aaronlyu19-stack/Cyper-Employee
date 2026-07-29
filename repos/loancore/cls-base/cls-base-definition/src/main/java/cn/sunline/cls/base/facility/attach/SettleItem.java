/**
 * 
 */
package cn.sunline.cls.base.facility.attach;

import cn.sunline.cls.base.facility.attach.WaiveItem;
import cn.sunline.cls.base.facility.trial.LoanSettleTrialItem;

/** 
 * 提前结清Attach
 * 
 * @author Lisy
 * @date 2017年3月16日
 * @version 1.0 
 */
public class SettleItem extends WaiveItem {

	public SettleItem(){}
	public SettleItem(LoanSettleTrialItem item){this.item=item;}
	// 结清试算
	private LoanSettleTrialItem item;
	
	public LoanSettleTrialItem getItem() {
		return item;
	}

	public void setItem(LoanSettleTrialItem item) {
		this.item = item;
	}
}
