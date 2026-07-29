package cn.caijiajia.lendengine.common.constant;

public enum EventDealWayEnum {
	SKIP_NOTIFY("SKIP NOTIFY_EVENT AND BUILD SYNC_EVENT"),
	NORMAL("NORMAL PROCESS");
	private String desc;

	EventDealWayEnum(String desc) {
		this.desc = desc;
	}
}
