package cn.caijiajia.channelcore.difference.jingdong.entity;

import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;

public class JingdongBizInfo extends RestFulResponseBody {
	private static final long serialVersionUID = 1755734841989518449L;
    /** 业务处理编码 **/
    private String bizCode = RespJingdongSysCode.SUCCESS.getCode();
    /** 业务处理描述 **/
    private String bizMsg = RespJingdongSysCode.SUCCESS.getMsg();

	/**
	 * JingdongBizInfo
	 * @param bizCode bizCode
	 * @param bizMsg bizMsg
	 */
	public JingdongBizInfo(String bizCode, String bizMsg) {
		super();
		this.bizCode = bizCode;
		this.bizMsg = bizMsg;
	}

	/**
	 * JingdongBizInfo
	 */
	public JingdongBizInfo() {
		super();
	}

	/**
	 * getBizCode
	 * @return bizCode
	 */
	public String getBizCode() {
		return bizCode;
	}

	/**
	 * setBizCode
	 * @param bizCode bizCode
	 */
	public void setBizCode(String bizCode) {
		this.bizCode = bizCode;
	}

	/**
	 * getBizMsg
	 * @return bizMsg
	 */
	public String getBizMsg() {
		return bizMsg;
	}

	/**
	 * setBizMsg
	 * @param bizMsg bizMsg
	 */
	public void setBizMsg(String bizMsg) {
		this.bizMsg = bizMsg;
	}
}
