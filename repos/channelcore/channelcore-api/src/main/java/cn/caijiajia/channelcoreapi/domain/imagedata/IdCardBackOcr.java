package cn.caijiajia.channelcoreapi.domain.imagedata;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

@Getter
@Setter
@ToString
@Accessors(chain = true)
public class IdCardBackOcr {
	/**
	 * 签发机关
	 */
	private String agency;
	/**
	 * 有效期
	 */
	private String validDate;

	/**
	 * 身份证OCR解析成功标识
	 */
	private Indicator idNoOcrParseSuccess;

	/**
	 * 失败描述
	 */
	private String msg ;
}
