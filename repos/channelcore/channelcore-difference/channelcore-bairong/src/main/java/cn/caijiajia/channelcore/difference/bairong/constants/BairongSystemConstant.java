package cn.caijiajia.channelcore.difference.bairong.constants;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.constants.enums.OccupationType;
import com.google.common.collect.Maps;

import java.util.Map;

/**
 * <strong>百融渠道系统常量</strong>
 */
public final class BairongSystemConstant {

	/** 百融 **/
	public static final String RouteName_Code="BRYC";

	public static final String API_APPEND_AUDIT_BRYC_PID="api_appen_audit_bryc_pid";

	public static final String API_APPEND_AUDIT_BRYC_AGENT_ID="api_appen_audit_bryc_agent_id";

	public static final String API_APPEND_AUDIT_BRYC_AGENT_NAME="api_appen_audit_bryc_agent_name";

	public static final String API_APPEND_AUDIT_BRYC_AMARK="api_appen_audit_bryc_amark";

	public static final String API_APPEND_AUDIT_BRYC_BMARK="api_appen_audit_bryc_bmark";

	public static final String API_APPEND_AUDIT_BRYC_CMARK="api_appen_audit_bryc_cmark";

	public static final String API_APPEND_AUDIT_BRYC_QUALITYMARK="api_appen_audit_bryc_qualitymark";

	public static final String API_APPEND_AUDIT_BRYC_LEVEL_MARK="api_appen_audit_bryc_level_mark";

	public static final String R_CHANNELCORE_R_BRYC_CREDIT_SUB_SCORE="r_channelcore_r_bryc_credit_sub_score";

	public static final String R_CHANNELCORE_R_BRYC_CREDIT_CONTROL_GROUP="r_channelcore_r_bryc_credit_control_group";

	/**
	 * 百融绑卡新流程二级渠道配置
	 */
	public static final String BIND_CARD_V2_AGENTID_LIST="bindCardV2AgentIdList";
	/**
	 * 百融授信跳过设备校验二级渠道配置
	 */
	public static final String APPLY_SKIP_DEVICE_CHECK_AGENT_ID_LIST="applySkipDeviceCheckAgentIdList";


	public static final Map<String, ApplyMarriageEnum> MARRY_STATUS = Maps.newHashMap();
	public static final Map<String, ApplyEducationEnum> EDUCATIONS = Maps.newHashMap();
	public static final Map<String, String> WORK_TYPS = Maps.newHashMap();

	static {
		//婚姻状况
		MARRY_STATUS.put("50001", ApplyMarriageEnum.MARRIAGED);
		MARRY_STATUS.put("50002", ApplyMarriageEnum.UN_MARRIAGED);
		MARRY_STATUS.put("50003", ApplyMarriageEnum.UN_MARRIAGED);
		MARRY_STATUS.put("50004", ApplyMarriageEnum.UN_MARRIAGED);
		MARRY_STATUS.put("50005", ApplyMarriageEnum.MARRIAGED);
		MARRY_STATUS.put("50006", ApplyMarriageEnum.OTHERS);
		//学历
		EDUCATIONS.put("30001", ApplyEducationEnum.DOCTOR);
		EDUCATIONS.put("30002", ApplyEducationEnum.POSTGRADUATE);
		EDUCATIONS.put("30003", ApplyEducationEnum.UNDERGRADUATE);
		EDUCATIONS.put("30004", ApplyEducationEnum.JUNIOR_COLLEGE);
		EDUCATIONS.put("30005", ApplyEducationEnum.SENIOR_SCHOOL);
		EDUCATIONS.put("30006", ApplyEducationEnum.JUNIOR_SCHOOL);
		EDUCATIONS.put("30007", ApplyEducationEnum.PRIMARY_SCHOOL);
		//工作性质
		WORK_TYPS.put("20001", OccupationType.CLERICA_STAFF.name());
		WORK_TYPS.put("20002", OccupationType.OPERATORS_OR_DRIVERS.name());
		WORK_TYPS.put("20003", OccupationType.AGRICULTURAL_WORKERS.name());
		WORK_TYPS.put("20004", OccupationType.AGRICULTURAL_WORKERS.name());
		WORK_TYPS.put("20005", OccupationType.AGRICULTURAL_WORKERS.name());
		WORK_TYPS.put("20006", OccupationType.AGRICULTURAL_WORKERS.name());
		WORK_TYPS.put("20007", OccupationType.OPERATORS_OR_DRIVERS.name());
		WORK_TYPS.put("20008", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20009", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20010", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20011", OccupationType.PROFESSIONALS.name());
		WORK_TYPS.put("20012", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20013", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20014", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20015", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20016", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20017", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20018", OccupationType.CLERICA_STAFF.name());
		WORK_TYPS.put("20019", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20020", OccupationType.CLERICA_STAFF.name());
		WORK_TYPS.put("20021", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20022", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20023", OccupationType.SALES_OR_SERVICE_WORKERS.name());
		WORK_TYPS.put("20024", OccupationType.EXECUTIVES.name());
		WORK_TYPS.put("20025", OccupationType.PROFESSIONALS.name());
		WORK_TYPS.put("20026", OccupationType.EXECUTIVES.name());
		WORK_TYPS.put("20027", OccupationType.CLERICA_STAFF.name());
		WORK_TYPS.put("20028", OccupationType.MILITARY.name());
		WORK_TYPS.put("20029", OccupationType.OTHERS.name());
		WORK_TYPS.put("20031", OccupationType.OPERATORS_OR_DRIVERS.name());


	}

}
