package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

@Getter
@AllArgsConstructor
public enum RespChannelCoreCode {
	/*
	 * 公共状态 
	 * */
    ////////////处理状态  提交成功 T 处理成功S 失败F 未知 U
	STATUS_T                                ("T", "提交成功"),
  	STATUS_S                          		("S", "处理成功"),
	STATUS_P                          		("P", "处理中"),
  	STATUS_F                         		("F", "处理失败"),
  	STATUS_U                         		("U", "未知"),
  	
  	STATUS_400                              ("400","客户端异常"),
  	STATUS_500                              ("500","服务端异常"),
  	SUCCESS                             	("200","成功"),

  	///////////
     ;
	/** 响应码 **/
    private String code;
    /** 描述 **/
    private String msg;


    public static boolean isSuccess(String code){
		return StringUtils.equals(STATUS_S.getCode(),code);
	}
	public static boolean isFailure(String code){
		return StringUtils.equals(STATUS_F.getCode(),code);
	}

}
