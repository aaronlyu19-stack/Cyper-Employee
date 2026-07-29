package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

public enum SequenceTypeEnum {

	ORDER_NO("orderNoPolicy","订单号");

	@Getter
	private String seqNoKey;
	@Getter
	private String caption;

	SequenceTypeEnum(String seqNoKey,String caption) {
		this.caption = caption;
		this.seqNoKey = seqNoKey;
	}


}
