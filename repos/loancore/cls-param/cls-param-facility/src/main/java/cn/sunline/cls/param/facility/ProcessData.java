package cn.sunline.cls.param.facility;

import java.io.Serializable;

import cn.sunline.cls.param.infrastructure.shared.enums.OptTypeDef;


/**
 *  optType:操作类型
 *  contentOld:变更前
 *  contentNew:变更后
 */
public class ProcessData implements Serializable{
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private OptTypeDef optType;

    private String contentOld;

    private String contentNew;

    public String getDifferenceField() {
        return differenceField;
    }

    public void setDifferenceField(String differenceField) {
        this.differenceField = differenceField;
    }

    private String differenceField;


	public OptTypeDef getOptType() {
		return optType;
	}

	public void setOptType(OptTypeDef optType) {
		this.optType = optType;
	}

	public String getContentOld() {
		return contentOld;
	}

	public void setContentOld(String contentOld) {
		this.contentOld = contentOld;
	}

	public String getContentNew() {
		return contentNew;
	}

	public void setContentNew(String contentNew) {
		this.contentNew = contentNew;
	}

    public ProcessData(OptTypeDef optType, String contentOld, String contentNew,String differenceField) {
        this.optType = optType;
        this.contentOld = contentOld;
        this.contentNew = contentNew;
        this.differenceField = differenceField;
    }

    public ProcessData() {
    }

    @Override
    public String toString() {
        return "ProcessData{" +
                "optType=" + optType +
                ", contentOld='" + contentOld + '\'' +
                ", contentNew='" + contentNew + '\'' +
                '}';
    }
}
