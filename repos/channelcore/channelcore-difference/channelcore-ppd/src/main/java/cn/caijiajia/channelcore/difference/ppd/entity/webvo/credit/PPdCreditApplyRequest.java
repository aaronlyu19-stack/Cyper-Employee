package cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <strong>审核申请</strong>
 * 
 * @author xun.wang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdCreditApplyRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -710695764726107362L;

	/**
	 * ID_Address_OCR : 山东省新泰市楼德镇西村301号
	 * ID_Due_time_OCR : 20171117-20371117
	 * ID_Ethnic_OCR : 汉
	 * ID_Issue_Org_OCR : 新泰市公安局
	 * ID_Negative : ["WTRzem9xdGV6eDV6Mzh6VzBNT0lpVEJ0S1BzUFJpbCtMNUJMRWNBMllxbWF5SXJZK0F5SlF2ekNKMmVsMWcxL1VmdUhkUWxlbFc2OUo5TUFNR01qZmtneW9hQ1I2eDlIakQrL29IYS96aHc9"]
	 * ID_Number_OCR : 37098219900617277
	 * ID_Positive : ["WTRzem9xdGV6eDV6Mzh6VzBNT0lpVmFNRFdxam81T0RPZ3RxSUJYbmpBeDF6cytaV2lyaWs4dU1Ud1FYd0N2SkdMMGx5WmhYR0VCcTRGTzQ2cW1Mc0t1YjdRUjR6cWtZc2J0VjFOdzllb2s9"]
	 * ID_Sex_OCR : 男
	 * Name_OCR : 张三
	 * addr_detail : 北京市市辖区东城区北京市丰台区马家堡西路
	 * app_location : {"address":"河北省唐山市路南区稻地镇唐柏路","lat":"39.54974","lon":"118.198642"}
	 * applyDetail : {"user_education":1,"user_marriage":1}
	 * creditInfo : {"creditLimit":3000,"creditScore":1,"creditScoreDetails":[{"score":1,"scoreType":"creditScore_v1"}],"idNo":"37098219900617277","mobile":"18612185147","realName":"张三"}
	 * emergency_contact_personA_name : 张三
	 * emergency_contact_personA_phone : 18611111111
	 * emergency_contact_personA_relationship : 2
	 * emergency_contact_personB_name : 然后
	 * emergency_contact_personB_phone : 18622222222
	 * emergency_contact_personB_relationship : 4
	 * orderInfo : {"order_no":"PP021386246407962394624697","product_id":60019}
	 * photo_assay : {"eyes_file":"WTRzem9xdGV6eDV6Mzh6VzBNT0lpZkx5MldMdEhwc09sUXN0VUNweHF5R2h1Z0tPcXVkT1JIMkN5M1p6NjJTMER4WW5IY0pKVVpIaFhaak9HRE5jWlJOMDFuQ1hmbWdJdTg3cWtxOEhyUGM9","mouth_file":"WTRzem9xdGV6eDV6Mzh6VzBNT0lpU1Q3SEt2MlA3d1ExaWJra2hDZitRSXF0elVINnM5ZjVQWXU5bkd4S1kyRjB4WEdDV1NoUU1vT2ViaGxEWlFCMG8yaVZPMHRYMTB0anZqcEQ1U04yTGM9","shook_head_file":"WTRzem9xdGV6eDV6Mzh6VzBNT0lpZjNQek5FSHRmaXV4dkxmaTVmbVI5S2xuNXc5WTR3YzFOTTZveUNPVXlxdzlhc3VCOS83VWxrK0l6N2t1aFBhUWlrcXpPd05BWkwvSWI5c2xGTldveGc9"}
	 * platform : Android
	 */
	@NotNull(message = "订单信息不能为空")
	private OrderInfoBean orderInfo;
	@NotNull(message = "预授信基础信息不能为空")
	private CreditInfoBean creditInfo;
	@JSONField(name = "app_location")
	private AppLocationBean appLocation;
	@NotNull(message = "补充信息不能为空")
	private ApplyDetailBean applyDetail;

	@JSONField(name = "ID_Address_OCR")
	private String idAddressOCR;
	@NotBlank(message = "OCR身份证有效期不能为空")
	@JSONField(name = "ID_Due_time_OCR")
	private String idDueTimeOCR;
	@NotBlank(message = "OCR民族不能为空")
	@JSONField(name = "ID_Ethnic_OCR")
	private String idEthnicOCR;
	@NotBlank(message = "OCR签发机关不能为空")
	@JSONField(name = "ID_Issue_Org_OCR")
	private String idIssueOrgOCR;
	@NotBlank(message = "OCR身份证号不能为空")
	@JSONField(name = "ID_Number_OCR")
	private String idNumberOCR;
	@NotBlank(message = "OCR性别不能为空")
	@JSONField(name = "ID_Sex_OCR")
	private String idSexOCR;
	@NotBlank(message = "OCR姓名不能为空")
	@JSONField(name = "Name_OCR")
	private String nameOCR;
	@JSONField(name = "addr_detail")
	private String addrDetail;

	private String identifyScore;
	private String identifyResult;
	private String hackScore;
	private String supplier="TC";

	@NotNull(message = "联系人A姓名不能为空")
	@JSONField(name = "emergency_contact_personA_name")
	private String emergencyContactPersonAName;
	@NotNull(message = "联系人A手机号不能为空")
	@Length(min = 11, max = 11, message = "mobile(手机号码)长度不符合要求")
	@JSONField(name = "emergency_contact_personA_phone")
	private String emergencyContactPersonAPhone;
	@JSONField(name = "emergency_contact_personA_relationship")
	private String emergencyContactPersonARelationship;
	@NotNull(message = "联系人B姓名不能为空")
	@JSONField(name = "emergency_contact_personB_name")
	private String emergencyContactPersonBName;
	@NotNull(message = "联系人B手机号不能为空")
	@Length(min = 11, max = 11, message = "mobile(手机号码)长度不符合要求")
	@JSONField(name = "emergency_contact_personB_phone")
	private String emergencyContactPersonBPhone;
	@JSONField(name = "emergency_contact_personB_relationship")
	private String emergencyContactPersonBRelationship;


	@JSONField(name = "emergency_contact_personC_name")
	private String emergencyContactPersonCName;
	@JSONField(name = "emergency_contact_personC_phone")
	private String emergencyContactPersonCPhone;
	@JSONField(name = "emergency_contact_personC_relationship")
	private String emergencyContactPersonCRelationship;

	@JSONField(name = "emergency_contact_personD_name")
	private String emergencyContactPersonDName;
	@JSONField(name = "emergency_contact_personD_phone")
	private String emergencyContactPersonDPhone;
	@JSONField(name = "emergency_contact_personD_relationship")
	private String emergencyContactPersonDRelationship;


	@JSONField(name = "emergency_contact_personE_name")
	private String emergencyContactPersonEName;
	@JSONField(name = "emergency_contact_personE_phone")
	private String emergencyContactPersonEPhone;
	@JSONField(name = "emergency_contact_personE_relationship")
	private String emergencyContactPersonERelationship;


	@NotNull(message = "活体检查图片不能为空")
	@JSONField(name = "photo_assay")
	private PhotoAssayBean photoAssay;
	private String platform;
	@NotNull(message = "身份证反面照片不能为空")
	@JSONField(name = "ID_Negative")
	private List<String> idNegative;
	@NotNull(message = "身份证正面照片不能为空")
	@JSONField(name = "ID_Positive")
	private List<String> idPositive;

	private String ip;
	@JSONField(name = "device_info")
	private DeviceInfo deviceInfo;
	@JSONField(name = "work_info")
	private WorkInfo workInfo;


	@Data
	public static class AppLocationBean {
		/**
		 * address : 河北省唐山市路南区稻地镇唐柏路
		 * lat : 39.54974
		 * lon : 118.198642
		 */
		private String address;
		private String lat;
		private String lon;
	}
	@Data
	public static class ApplyDetailBean {
		/**
		 * user_education : 1
		 * user_marriage : 1
		 */
		@NotNull(message = "教育程度不能为空")
		@JSONField(name = "user_education")
		private Integer userEducation;
		@NotNull(message = "婚姻状态不能为空")
		@JSONField(name = "user_marriage")
		private Integer userMarriage;
//		@NotNull(message = "婚姻状态不能为空")
		@JSONField(name = "is_op_type")
		private Integer isOpType;

	}
	@Data
	public static class CreditInfoBean {
		private Integer creditScore;
		@NotNull(message = "授信额度不能为空")
		private Float creditLimit;
		@NotBlank(message = "手机号不能为空")
		@Length(min = 11, max = 11, message = "mobile(手机号码)长度不符合要求")
		private String mobile;
		private List<CreditScoreDetailsBean> creditScoreDetails;

	}
	@Data
	public static class CreditScoreDetailsBean {
		private Integer score;
		private String scoreType;
	}

	@Data
	public static class OrderInfoBean {
		/**
		 * order_no : PP021386246407962394624697
		 * product_id : 60019
		 */
		@NotBlank(message = "订单编号不能为空")
		@JSONField(name = "order_no")
		private String orderNo;
		@JSONField(name = "product_id")
		private String productId;
	}

	@Data
	public static class PhotoAssayBean {
		/**
		 * eyes_file : WTRzem9xdGV6eDV6Mzh6VzBNT0lpZkx5MldMdEhwc09sUXN0VUNweHF5R2h1Z0tPcXVkT1JIMkN5M1p6NjJTMER4WW5IY0pKVVpIaFhaak9HRE5jWlJOMDFuQ1hmbWdJdTg3cWtxOEhyUGM9
		 * mouth_file : WTRzem9xdGV6eDV6Mzh6VzBNT0lpU1Q3SEt2MlA3d1ExaWJra2hDZitRSXF0elVINnM5ZjVQWXU5bkd4S1kyRjB4WEdDV1NoUU1vT2ViaGxEWlFCMG8yaVZPMHRYMTB0anZqcEQ1U04yTGM9
		 * shook_head_file : WTRzem9xdGV6eDV6Mzh6VzBNT0lpZjNQek5FSHRmaXV4dkxmaTVmbVI5S2xuNXc5WTR3YzFOTTZveUNPVXlxdzlhc3VCOS83VWxrK0l6N2t1aFBhUWlrcXpPd05BWkwvSWI5c2xGTldveGc9
		 */
		@JSONField(name = "eyes_file")
		private String eyesFile;
		@NotBlank(message = "张嘴照片地址不能为空")
		@JSONField(name = "mouth_file")
		private String mouthFile;
		@JSONField(name = "shook_head_file")
		private String shookHeadFile;
		@JSONField(name = "node_head_file")
		private String nodeHeadFile;
	}

	@Data
	public static class DeviceInfo{

		/**
		 * platform : Android
		 * android_id : f2a9815fd9dabae3
		 * bettary : 0.51
		 * device_id : 860341041709970
		 * device_info : HONORHRY-AL00Ta
		 * dns : 192.168.1.1
		 * IMEI : 860341041709970
		 * IMSI : 460025230366790
		 * is_root : false
		 * is_simulator : false
		 * mac : 48: 3f: e9: 3b: ba: 3d
		 * memory : 5965946880
		 * os_type : Android
		 * os_version : 10
		 * storage : 118977724416
		 * tele_num : 46002
		 * udid : 860341041709970
		 * unuse_storage : 72418873344
		 * wifi : true
		 * gps_logitude : 117.796191
		 * gps_latitude : 24.395828
		 * ip : 117.31.107.87
		 */

		private String platform;
		@JSONField(name = "android_id")
		private String androidId;
		private Double bettary;
		@JSONField(name = "device_id")
		private String deviceId;
		@JSONField(name = "device_info")
		private String deviceInfo;
		private String dns;
		private String IMEI;
		private String IMSI;
		@JSONField(name = "is_root")
		private String isRoot;
		@JSONField(name = "is_simulator")
		private String isSimulator;
		private String mac;
		private String memory;
		@JSONField(name = "os_type")
		private String osType;
		@JSONField(name = "os_version")
		private String osVersion;
		private String storage;
		@JSONField(name = "tele_num")
		private String teleNum;
		private String udid;
		@JSONField(name = "unuse_storage")
		private String unuseStorage;

		private Boolean wifi;
		@JSONField(name = "wifi_name")
		private String wifiName;
		@JSONField(name = "gps_logitude")
		private String gpsLogitude;
		@JSONField(name = "gps_latitude")
		private String gpsLatitude;
		private String ip;
		private String idfa;
		private String idfv;

	}

	@Data
	public static class WorkInfo {
		private String name;
		private String address;
	}
}
