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
public class IdCardFrontOcr {
	/**
	 * 生日
	 */
	private String birthday;
	/**
	 * 住址
	 */
	private String address;
	/**
	 * 性别
	 */
	private String gender;
	/**
	 * 民族
	 */
	private String nation;
	/**
	 * 姓名
	 */
	private String name;
	/**
	 * 号码
	 */
	private String cardId;

	/**
	 * 身份证OCR解析成功标识
	 */
	private Indicator idNoOcrParseSuccess;

	/**
	 * 失败描述
	 */
	private String msg ;
}
