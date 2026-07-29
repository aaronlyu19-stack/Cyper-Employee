package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import java.util.Date;
import java.util.List;
import java.util.Map;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendInfoReq;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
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
public class CreditApplyRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 1226429091403009998L;

	private String cuid;

	@FlowNodeBizData(type = ContextBizDataType.NO)
	private String applyNo;
	@ApiModelProperty("用户基本信息")
	private UserBaseInfoReq userBaseInfoBO;

	@ApiModelProperty("身份证信息")
	private IdentificationInfoReq identificationInfoBO;

	@ApiModelProperty("人脸信息")
	private FaceInfoReq faceInfoBO;

	@ApiModelProperty("通话记录信息")
	private ContactInfoReq contactInfoBO;

	@ApiModelProperty("信用卡信息")
	private CreditCardInfoReq creditCardInfoBO;

	@ApiModelProperty("储蓄卡信息")
	private DebitCardInfoReq debitCardInfoBo;

	private List<CardInfoReq> cardInfoList;

	@ApiModelProperty("定位信息")
	private LBSInfoReq lbsInfoBO;

	@ApiModelProperty("设备信息")
	private DeviceInfoReq deviceInfoBO;
	@ApiModelProperty("申请时间线")
	private List<ApplyTimeLineReq> applyTimeLineBOList;
	@ApiModelProperty("操作记录")
	private List<OperationLogReq> operationLogBOList;

	@ApiModelProperty("拓展信息")
	private Map<String, Object> extendData;

	@ApiModelProperty("完成 OCR 的系统,H5进件需要")
	private String ocrOsType;

	//ocr系统版本号
	@ApiModelProperty("完成 OCR 系统版本号,H5进件需要")

	private String ocrOsVersionCode;

	//地推step的lbs信息
	@ApiModelProperty("进件每一步定位信息,H5进件需要")
	private List<DirectMarketingLBSReq> directMarketingLBSInfos;

	@ApiModelProperty("借款意愿信息")
	private LoanIntentReq loanIntentBO;

	@ApiModelProperty("影像采集信息")
	private ImageReq imageBO;

	@ApiModelProperty("案件注记")
	private MarkReq markBO;

	@ApiModelProperty("主任审核信息")
	private ReviewInfoReq reviewInfoBO;

	@ApiModelProperty("申请企业信息")
	private CompanyInfoReq companyInfoBo;

	@ApiModelProperty("内部逻辑使用,无效传递")
	private Date createdAt;
	@ApiModelProperty("内部逻辑使用,无效传递")
	private Date updatedAt;

	@ApiModelProperty("申请渠道1")
	private String channelReason1;

	@ApiModelProperty("申请渠道2")
	private String channelReason2;

	@ApiModelProperty("申请渠道3")
	private String channelReason3;

	@ApiModelProperty("申请渠道4")
	private String channelReason4;

	@ApiModelProperty("最终绑卡类型")
	private String bindCardType;

	@ApiModelProperty("申请步骤,多个步骤以逗号分隔")
	private String applyStep;

	@ApiModelProperty("选择审核策略的基本数据")
	private DecisionChoseInfoReq decisionChoseInfo;

	private String fundSource;

	@ApiModelProperty("申请的业务类型")
	private String applyBizType;

	@ApiModelProperty("申请的产品")
	private String applyProduct;

	@ApiModelProperty("渠道个性化参数")
	private JSONObject channelParams;

	@ApiModelProperty("授信id")
	private String lawId;

	@ApiModelProperty("外部用户id")
	private String userId;

	@ApiModelProperty("渠道")
	private String channel;

	/**
	 * 渠道扩展参数
	 */
	@ApiModelProperty("渠道扩展参数")
	private ExtendInfoReq extendInfoReq;
	/**
	 * 内部用户id
	 */
	@ApiModelProperty("内部用户id")
	private String uid;
}
