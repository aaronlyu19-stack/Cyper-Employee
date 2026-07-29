
package cn.caijiajia.channelcore.constants.enums;

public enum OrderTypeEnum {
    BT("重资产"), TT("轻资产");

    private String desc;

    OrderTypeEnum(String desc) {
        this.desc = desc;
    }

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}
    
}
