package cn.sunline.cls.param.def;

import cn.sunline.cls.param.enums.ApprovalStatus;

import java.io.Serializable;

public class UnifiedParameter implements Serializable {
	private static final long serialVersionUID = 8661012229808177026L;

	private String parameterXML;

	private Integer version;

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

    /**
	 * 参数对应的XStream版的XML字符串
	 */
	public String getParameterXML() {
		return parameterXML;
	}

	public void setParameterXML(String parameterXML) {
		this.parameterXML = parameterXML;
	}

    @Override
    public String toString() {
        return "UnifiedParameter{" +
                "parameterXML='" + parameterXML + '\'' +
                ", version=" + version +
                '}';
    }
}
