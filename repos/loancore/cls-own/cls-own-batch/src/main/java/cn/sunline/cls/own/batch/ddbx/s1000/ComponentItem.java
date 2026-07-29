package cn.sunline.cls.own.batch.ddbx.s1000;

import java.io.Serializable;
import java.math.BigDecimal;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import cn.sunline.common.struct.CChar;

/**
 * 大地保险每日日终文件
 * 
 * @author gaomeiling
 *
 */
public class ComponentItem implements Serializable {
	private static final long serialVersionUID = 1L;
	// 金额
	@CChar(value = 15, pointSupported = true, order = 1300)
	public BigDecimal amount;
	// 类型
	@CChar(value = 20, order = 1400)
	public String type;
	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.SHORT_PREFIX_STYLE);
	}
}
