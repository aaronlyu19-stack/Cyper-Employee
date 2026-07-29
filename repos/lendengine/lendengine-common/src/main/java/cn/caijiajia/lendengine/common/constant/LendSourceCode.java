package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * @Auther: houjun
 * @Date: 2018/6/7 15:41
 * @Description: 借款来源枚举
 */
@Deprecated
public enum LendSourceCode {
	/**
	 * lendSourceCode
	 */
	H5("h5"),
	CALLBOX("外呼"),
	APP("app"),
	HB("还呗"),
	HB_CASH("还享借"),
	HB_PAY("还享花"),
	LANSHAN("蓝山"),
	STAGESTORE("商城分期"),
	ZAIMI_STORE("在米商城"),
	// REQ-29933 API渠道中文名称统一标准
	API_BAIDU("百度渠道"),
	API_RONG360("融360渠道"),
	API_FANLI("返利渠道"),
	API_WACAI("挖财渠道"),
	API_JIXIAN("极限渠道"),
	API_U51("U51渠道"),
	API_ZHAOLIAN("招联渠道"),
	API_TONGCHENG("同程"),
	API_JIANBING("51公积金"),
	API_SINA("新浪"),
	API_TOUTIAO("头条"),
	API_BEE("蜜小蜂"),
	API_QIHU360("奇虎360"),
	API_ZHONGXIN("中信信期贷"),
	HNB("还呗"),
	API_KY("快鱼分期"),
	API_HELLO("哈啰（API）"),
	HB_DS("直销渠道"),
	API_PPD("拍拍贷（API）"),
	API_TCJR("甜橙借钱（API）"),
	API_VIVO("VIVO（API）"),
	API_BRYC("百融（API）"),
	API_WYD("联通（API）"),
	API_DDJR("滴滴（API）"),
	API_ELMAPI("饿了么（API）"),
	API_ZAXD ("众安（API）"),
	WEAPP ("微信小程序"),
	API_JDJQ ("京东（API）"),
	HB_FZZX("分众专享"),
	HB_ZHXLOAN("禾享贷"),
	WEAPP_ZHXLOAN("禾享贷"),
	WEAPP_CASH("还享借"),
	API_TCKJ ("58同城（API）"),
	API_TCFQ ("甜橙橙分期（API）"),
	API_SKZX ("360借条（API）"),
	ALIPAY_H5("H5全流程-支付宝"),
	BAIDUMINI("百度小程序"),
	API_AQY("爱奇艺（API）"),
	API_FQL("分期乐（API）"),
	API_YQG("洋钱罐（API）"),
	API_XYKD("小赢（API）"),
	DOUYINMINI("抖音小程序"),
	API_DXM("度小满（API）"),
	API_NWD("你我贷（API）"),
	API_YXH("宜享花（API）"),
	API_KSQB("快手36（API）"),
	API_MSXJ("马消（API）"),
	API_HTJR("OPPO（API）"),
	API_RD_VIVO("VIVO（融担）"),
	API_KSJQ("快手24（API）"),
	API_JXH("戒享花（API）"),
	API_LXJ("乐享借（API）"),
	API_SMY("省呗（API）"),
	API_HYJQ("花鸭借钱（API）"),
	API_TRIP("携程金融（API）"),
	API_XYKJ("信也科技（API）"),
	API_GMJR("国美金融（API）"),
	API_ZYQ("哈啰联营（API）"),
	;

	@Getter
	private String caption;

	LendSourceCode(String caption) {
		this.caption = caption;
	}


	/**
	 * 根据value获取枚举
	 *
	 * @param value 值
	 * @return 返回枚举
	 */
	public static LendSourceCode forName(String value) {
		if ("外呼".equals(value))
			return CALLBOX;
		return LendSourceCode.valueOf(value);
	}



	public static boolean isH5(String value) {
		return H5.name().equals(value);
	}

	public static boolean isH5(LendSourceCode value) {
		return H5.equals(value);
	}

	@Deprecated
	public boolean isH5() {
		return H5.equals(this);
	}

	public static boolean isCallbox(String value) {
		return CALLBOX.name().equals(value);
	}

	public static boolean isCallbox(LendSourceCode value) {
		return CALLBOX.equals(value);
	}

	@Deprecated
	public boolean isCallbox() {
		return CALLBOX.equals(this);
	}

	@Deprecated
	public static boolean isApp(String value) {
		return APP.name().equals(value);
	}

	public static boolean isApp(LendSourceCode value) {
		return APP.equals(value);
	}

	@Deprecated
	public boolean isApp() {
		return APP.equals(this);
	}

	@Deprecated
	public boolean isApi() {
		return this.name().startsWith("API_");
	}

	@Deprecated
	public static boolean isApi(String value) {
		if (value == null)
			return false;
		return value.startsWith("API_");

	}

	@Deprecated
	public static boolean isApi(LendSourceCode value) {
		if (value == null)
			return false;
		return value.name().startsWith("API_");

	}

	public static boolean isApiBaidu(String value) {
		return API_BAIDU.name().equals(value);
	}

	public static boolean isApiBaidu(LendSourceCode value) {
		return API_BAIDU.equals(value);
	}

	public boolean isApiBaidu() {
		return API_BAIDU.equals(this);
	}

	public static boolean isApiRong360(String value) {
		return API_RONG360.name().equals(value);
	}

	public static boolean isApiRong360(LendSourceCode value) {
		return API_RONG360.equals(value);
	}

	public boolean isApiRong360() {
		return API_RONG360.equals(this);
	}

	public static boolean isApiFanli(String value) {
		return API_FANLI.name().equals(value);
	}

	public static boolean isApiFanli(LendSourceCode value) {
		return API_FANLI.equals(value);
	}

	public boolean isApiFanli() {
		return API_FANLI.equals(this);
	}

	public static boolean isApiWacai(String value) {
		return API_WACAI.name().equals(value);
	}

	public static boolean isApiWacai(LendSourceCode value) {
		return API_WACAI.equals(value);
	}

	public boolean isApiWacai() {
		return API_WACAI.equals(this);
	}

	public static boolean isApiU51(String value) {
		return API_U51.name().equals(value);
	}

	public static boolean isApiU51(LendSourceCode value) {
		return API_U51.equals(value);
	}

	public boolean isApiU51() {
		return API_U51.equals(this);
	}

	public static boolean isApiZhaolian(String value) {
		return API_ZHAOLIAN.name().equals(value);
	}

	public static boolean isApiZhaolian(LendSourceCode value) {
		return API_ZHAOLIAN.equals(value);
	}

	public boolean isApiZhaolian() {
		return API_ZHAOLIAN.equals(this);
	}

	public static boolean isApiTongcheng(String value) {
		return API_TONGCHENG.name().equals(value);
	}

	public static boolean isApiTongcheng(LendSourceCode value) {
		return API_TONGCHENG.equals(value);
	}

	public boolean isApiTongcheng() {
		return API_TONGCHENG.equals(this);
	}

	public static boolean isApiJianbing(String value) {
		return API_JIANBING.name().equals(value);
	}

	public static boolean isApiJianbing(LendSourceCode value) {
		return API_JIANBING.equals(value);
	}

	public boolean isApiJianbing() {
		return API_JIANBING.equals(this);
	}

	public static boolean isLanshan(String value) {
		return LANSHAN.name().equals(value);
	}

	public static boolean isLanshan(LendSourceCode value) {
		return LANSHAN.equals(value);
	}

	public boolean isLanshan() {
		return LANSHAN.equals(this);
	}

	public static boolean isApiZhongxin(String value) {
		return API_ZHONGXIN.name().equals(value);
	}

	public static boolean isApiZhongxin(LendSourceCode value) {
		return API_ZHONGXIN.equals(value);
	}

	public boolean isApiZhongxin() {
		return API_ZHONGXIN.equals(this);
	}

	public static boolean isApiJixian(String value) {
		return API_JIXIAN.name().equals(value);
	}

	public static boolean isApiJixian(LendSourceCode value) {
		return API_JIXIAN.equals(value);
	}

	public boolean isApiJixian() {
		return API_JIXIAN.equals(this);
	}

	public static boolean isStagestore(String value) {
		return STAGESTORE.name().equals(value);
	}

	public static boolean isStagestore(LendSourceCode value) {
		return STAGESTORE.equals(value);
	}

	public boolean isStagestore() {
		return STAGESTORE.equals(this);
	}

	public static boolean isHbDs(String value) {
		return HB_DS.name().equals(value);
	}

	public static boolean isHbDs(LendSourceCode value) {
		return HB_DS.equals(value);
	}

	public static String nomalizeChannel(LendSourceCode lendSource) {
		if (lendSource == null)
			return "unknown";
		if (lendSource.isH5()) {
			return "H5_APPLY";
		} else if (lendSource.isCallbox()) {
			return "CALLBOX";
		} else if (lendSource.isApp()) {
			return "HNB";
		} else if (lendSource.isApiRong360()) {
			return "RONG360";
		} else if (lendSource.isApiFanli()) {
			return "FANLI";
		} else if (lendSource.isApiU51()) {
			return "U51";
		} else if (lendSource.isApiZhaolian()) {
			return "ZHAOLIAN";
		} else if (lendSource.isApiWacai()) {
			return "WACAI";
		} else if (lendSource.isApiTongcheng()) {
			return "TONGCHENG";
		} else if (lendSource.isApiJianbing()) {
			return "JIANBING";
		} else if (lendSource.isLanshan()) {
			return "jxd";
		} else if (lendSource.isApi()) {
			return StringUtils.removeStart(lendSource.name(), "API_");
		} else if (lendSource.isStagestore()) {
			return "HNB";            //跟loan确认过传HNB无影响
		}
		return lendSource.name();
	}


	public static String deNormalizeChannel(String channelCode) {

		if (StringUtils.isEmpty(channelCode)) {
			return "unknown";
		}
		switch (channelCode) {
			case "H5_APPLY":
				return H5.name();
			case "CALLBOX":
				return CALLBOX.name();
			case "HNB":
				return HNB.name();
			case "RONG360":
				return API_RONG360.name();
			case "FANLI":
				return API_FANLI.name();
			case "U51":
				return API_U51.name();
			case "ZHAOLIAN":
				return API_ZHAOLIAN.name();
			case "WACAI":
				return API_WACAI.name();
			case "TONGCHENG":
				return API_TONGCHENG.name();
			case "JIANBING":
				return API_JIANBING.name();
			case "jxd":
				return LANSHAN.name();
			default:
				try {
					LendSourceCode lendSourceCode = LendSourceCode.valueOf(channelCode);
					return lendSourceCode.name();
				} catch (Exception e) {
				}
				StringBuilder sb = new StringBuilder();
				sb.append("API_").append(channelCode);
				try {
					LendSourceCode lendSourceCode = LendSourceCode.valueOf(sb.toString());
					return lendSourceCode.name();
				} catch (Exception e1) {
				}
				//最后无法匹配的兜底策略
				return "unknown";
		}
	}


}
