package cn.sunline.cls.own.batch.ledger;

import java.io.Serializable;
import java.util.List;

import cn.caijiajia.standingbook.common.req.SelfStageOrder;

/**
 * 台账请求报文请求体
 * @author Lenovo
 *
 */
public class StandingBookReq implements Serializable {

	private static final long serialVersionUID = 1L;
	
		private String requestSerial;
		
		private List<SelfStageOrder> selfStageOrders;
		
		public String getRequestSerial() {
			return requestSerial;
		}

		public void setRequestSerial(String requestSerial) {
			this.requestSerial = requestSerial;
		}

		public List<SelfStageOrder> getSelfStageOrders() {
			return selfStageOrders;
		}

		public void setSelfStageOrders(List<SelfStageOrder> selfStageOrders) {
			this.selfStageOrders = selfStageOrders;
		}

		

}
