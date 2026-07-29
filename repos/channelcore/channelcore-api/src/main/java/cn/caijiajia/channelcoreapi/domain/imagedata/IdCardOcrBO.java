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
public class IdCardOcrBO {
	/**
	 * 身份证反面（资信返回首字母大写）
	 */
	private IdCardBackOcr IdCardBackOcr;
	
	/**
	 * 身份证正面（资信返回首字母大写）
	 */
	private IdCardFrontOcr IdCardFrontOcr;

	/**
	 * 身份证OCR解析成功标识
	 */
	private Indicator idNoOcrParseSuccess;

	/**
	 * 失败描述
	 */
	private String msg ;
}
