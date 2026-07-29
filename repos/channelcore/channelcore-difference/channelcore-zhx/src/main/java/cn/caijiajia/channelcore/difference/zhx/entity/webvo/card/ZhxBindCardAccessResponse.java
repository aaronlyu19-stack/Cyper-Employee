package cn.caijiajia.channelcore.difference.zhx.entity.webvo.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder(builderMethodName = "ZhxBindCardAccessResponse")
@NoArgsConstructor
@AllArgsConstructor
public class ZhxBindCardAccessResponse extends DefaultResponseBody{
	private static final long serialVersionUID = -6925213164198234542L;
	/** 是否允许准入借款（true(允许准入接口)|false(不允许准入接口)） **/
	// true -- 无需进入绑卡
	@Builder.Default
	private Boolean allowed = true;
	/** 允许准入会有值 **/
	private ZhxBindCardInfo zhxBindCardInfo ;
	
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
	@Setter
	@Builder
	public static class ZhxBindCardInfo {
		/** 身份证号 **/
	    private String idNo;
        /** 银行卡预留手机号 **/
	    private String mobile;
        /** 姓名 **/
	    private String name;
        /** 银行卡号 **/
	    private String bankCardNo;
        /** 卡类型 **/
	    private String cardType;
        /** 卡CODE **/
	    private String bankCode;
        /** 卡名称 **/
	    private String bankName;
        /** 签约状态 **/
	    private String signStatus;
		/** 签约次数 **/
		private Integer signNum;
		
		private String assetBank;
	}

	public Boolean getAllowed() {
		return allowed;
	}

	public void setAllowed(Boolean allowed) {
		this.allowed = allowed;
	}

	public ZhxBindCardInfo getZhxBindCardInfo() {
		return zhxBindCardInfo;
	}

	public void setZhxBindCardInfo(ZhxBindCardInfo zhxBindCardInfo) {
		this.zhxBindCardInfo = zhxBindCardInfo;
	}
	
}
