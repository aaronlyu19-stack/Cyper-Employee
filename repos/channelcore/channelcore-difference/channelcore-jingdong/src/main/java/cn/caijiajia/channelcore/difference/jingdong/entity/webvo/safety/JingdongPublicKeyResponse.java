package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.safety;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;

public class JingdongPublicKeyResponse extends JingdongBizInfo {
	private static final long serialVersionUID = -2356976545739136309L;
    /** 公钥证书信息 **/
	private String cert ;
	
	public String getCert() {
		return cert;
	}
	public void setCert(String cert) {
		this.cert = cert;
	}
}
