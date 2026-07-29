package cn.caijiajia.channelcoreapi.domain.imagedata;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

@Getter
@Setter
@ToString
@Accessors(chain = true)
public class IdCardOcrCommonBO {
	/**
	 * 渠道名
	 */
	private String channel;

	/**
	 * 渠道流水
	 */
	private String serial;

	 /**
	 * 渠道用户id
	 */
	 private String uid;

	 /**
	 * 渠道用户cuid
	 */
	 private String cuid;

	 /**
	 * ocr场景
	 */
	 private OcrSceneType ocrSceneType;


	/**
	 * 渠道用户身份证信息
	 */
	private IdentificationInfo identificationInfo;

	/**
	 * 身份证有效
	 */
	private Indicator validIdentificationInfo;
}
