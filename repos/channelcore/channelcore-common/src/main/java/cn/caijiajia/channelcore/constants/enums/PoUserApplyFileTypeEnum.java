package cn.caijiajia.channelcore.constants.enums;

import java.util.HashMap;
import java.util.Map;

import org.springframework.util.Assert;

import cn.hutool.core.util.StrUtil;

/**
 * <strong>授信申请表影像件类型字段枚举值</strong>
 * 表：bus_user_apply_file
 * 字段：type
 * 
 */
public enum PoUserApplyFileTypeEnum {
	//活体识别-人脸大头照
	FACE_PHOTO("facePhoto","FACE_PHOTO"),
	//活体识别-第一张
	FACE01("face01","FACE01"),
	//活体识别-第二张
	FACE02("face02","FACE02"),
	//活体识别-第三张
    FACE03("face03","FACE03"),
    //活体识别-第四张
    FACE04("face04","FACE04"),
    //身份证-正面
    IDCARD_FRONT("idCardFront","IDCARD_FRONT"),
    //身份证-反面
    IDCARD_BACK("idCardBack","IDCARD_BACK")
    
	;
	//type字段枚举值查找
	static Map<String,PoUserApplyFileTypeEnum> poUserApplyFileTypeEnum=new HashMap<String,PoUserApplyFileTypeEnum>();
	
    static {
    	PoUserApplyFileTypeEnum[] typeEnums = PoUserApplyFileTypeEnum.values();
        for (PoUserApplyFileTypeEnum typeEnum : typeEnums) {
        	poUserApplyFileTypeEnum.put(typeEnum.getValue(), typeEnum);
		}
    }
	
    public static PoUserApplyFileTypeEnum valueOfType(String type) {
    	PoUserApplyFileTypeEnum enumType = PoUserApplyFileTypeEnum.poUserApplyFileTypeEnum.get(type);
    	Assert.isTrue(enumType!=null, StrUtil.format("type:{} 参数不合法,请检查", type));
    	return enumType;
    }
    
    
	/** 数据库存的值 **/
	private String value ;
	/** 影像中心映射值 **/
	private String imagedata ;
	
	private PoUserApplyFileTypeEnum(String value, String imagedata) {
		this.value = value;
		this.imagedata = imagedata;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public String getImagedata() {
		return imagedata;
	}
	public void setImagedata(String imagedata) {
		this.imagedata = imagedata;
	}
}
