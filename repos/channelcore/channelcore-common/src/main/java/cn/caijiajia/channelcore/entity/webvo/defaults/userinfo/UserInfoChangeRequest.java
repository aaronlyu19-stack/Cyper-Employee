package cn.caijiajia.channelcore.entity.webvo.defaults.userinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

@Data
public class UserInfoChangeRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -6980723790706685202L;

	/**
	 * 渠道方用户id
	 */
	private String userId;

	/**
	 * 姓名
	 */
	private String name;

	/**
	 * 授信申请单号
	 */
	private String applyNo;

	//身份证号
	private String identificationNo;

	//身份证有效期开始时间
	private String cardValidDateBegin;

	//身份证有效期结束时间
	private String cardValidDateEnd;

	//民族
	private String nation;

	//性别
	private String sex;

	//发证机关
	private String issueGroup;

	//身份证地址
	private String identAddress;

	/**
	 * 身份证正面base64
	 */
	private String identFrontBase64;

	/**
	 * 身份证反面base64
	 */
	private String identBackBase64;
}
