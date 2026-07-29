package cn.caijiajia.channelcore.difference.hello.entity.webvo.credit;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <strong>审核申请</strong>
 * 
 * @author shaowei.duan
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloCreditApplyRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -710695764726107362L;
	/** 用户ID **/
	@NotBlank(message = "用户id不能为空")
	private String openId ;
	/** 申请单号 **/
	@NotBlank(message = "申请编号不能为空")
	private String creditApplyId;
	@NotBlank(message = "身份证号不能为空")
	private String idno;
	@NotBlank(message = "手机号不能为空")
	private String mobileNo;
	@NotBlank(message = "客户姓名不能为空")
	private String custName;

//	@NotBlank(message = "学历不能为空")
	private String education;//学历

	@NotBlank(message = "省份编码不能为空")
	private String province;
	@NotBlank(message = "城市编码不能为空")
	private String city;
	/** 区县名编码 **/
	private String district;
	@NotBlank(message = "居住地址不能为空")
	private String address;
	@NotBlank(message = "产品id不能为空")
	private String productId;
	/** 身份证有效期2019-01-01长期填2099-12-31 **/
	@NotBlank(message = "身份证有效期不能为空")
	private String certValidate;
	@NotBlank(message = "性别不能为空")
	private String certGender;//男or女
	@NotBlank(message = "生日不能为空")
	private String certBirthday;//生日1992-12-30

	private String facePoint;

	private String faceSource;

	private String companyProvince;

	private String companyCity;

	private String companyDistrict;

	private String companyAddress;

	private String companyName;

	private String marriage;

	private String workDegree;

	private String purpose;

	private String salary;
	@NotBlank(message = "证件地址不能为空")
	private String certAddress;//证件地址
	@NotBlank(message = "民族不能为空")
	private String certEthnic;//民族汉
	@NotBlank(message = "签订日期不能为空")
	private String certSignDate;//签订日期2014-11-08
	@NotBlank(message = "发卡机构不能为空")
	private String certIssueAuthority;//发卡机构
	@NotNull(message = "文件地址类型不能为空")
	private Integer imageKind=2;//地址类型1.sftp目录+文件(暂无)2.接口传递（推荐）默认：2
	@NotNull(message = "images不能为空")
	private  CreditApplyImages  images;//imageKind为2填写

	private JSONObject riskData;//风控特色字段根据具体业务确定字段
	@NotNull(message = "联系人不能为空")
	private List<ContactInfo> contacts;//联系人信息

	@Data
	@NoArgsConstructor
	public static class CreditApplyImages{
		@NotBlank(message = "身份证反面照片地址不能为空")
		private String idCardBackInfo;//身份证反面照片（url，有效期18小时）
		@NotBlank(message = "身份证正面照片地址不能为空")
		private String idCardFrontInfo;//身份证正面照片（url，有效期18小时
		@NotBlank(message = "活体照片地址不能为空")
		private String livingImageInfos;//活体照片(多张图片的地址放在list里)（url，有效期18小时）
	}
	/** 联系人 **/
	@Data
	@NoArgsConstructor
	public static class ContactInfo {
		/** 联系人关系 **/
		@NotBlank(message = "联系人类型不能为空")
		private String kind;
		/** 联系人姓名 **/
		@NotBlank(message = "联系人姓名不能为空")
		private String name;
		/** 联系人手机号 **/
		@NotBlank(message = "联系人手机号不能为空")
		private String mobile;

	}
}
