package cn.sunline.cls.own.batch.compen.s2000;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import cn.sunline.cls.own.batch.compen.s1000.CompenItem;
import cn.sunline.common.struct.CChar;

/**
 * CompenItem
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class CompenRespItem extends CompenItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	@CChar(value = 8, order = 2000)
	public String respCode;
	@CChar(value = 200, order = 2100)
	public String respDesc;
	
	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString(this, ToStringStyle.SHORT_PREFIX_STYLE);
	}
}
