package cn.caijiajia.channelcore.difference.vivo.enums;

public enum RespVivoSysCode {

	SUCCESS                             	("0000","提交成功") ,
	ERROR_400                               ("0001","客户端异常") ,
	ERROR_500                               ("0002","服务端异常") ,

	BIZ_SUCCESS("000000","成功"),
	NO_ORDER_NO("000200","无记录"),
	S00002("S00002","此卡未绑定"),
	RISK_DENY("S00003","风控拒绝"),
	PARAM_ERROR("S00007","参数错误"),
	REPEAT_ORDER("S00006","订单号重复"),
	USER_NOT_EXIST("S00010","用户不存在"),
	LEND_ORDER_NOT_EXIST("S00012","借款不存在"),
	S00012("S00012","借款不存在"),
	S00013("S00013","还款不存在"),
	S00015("S00015","提现订单号重复"),
	S00016("S00016","借款风控被拒"),
	S00020("S00020","资金方资金不足"),
	CAN_REPAY_NOT_EXIST("S00022","无应还款信息"),
	OTHER_REPAY_ERROR("S00099","其它原因还款失败且不重试"),
	MOBILE_ERROR("U00004","手机号不正确"),
	USER_ERROR("U99999","其他用户级别错误"),
	SERVICE_ERROR("S99998","其他系统业务级别错误"),
	BIZ_ERROR("S99999","其他系统业务级别错误"),
	NAME_IDNO_ERROR("U00056","优质用户贷中后置用户名身份证与授信不一致"),;

	/** 响应码 **/
    private String code;
    /** 描述 **/
    private String msg;

    private RespVivoSysCode(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

	public String getCode() {
		return code;
	}

	public String getMsg() {
		return msg;
	}

}
