/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.common.constant;

/**
 * @author Elliott
 *
 */
public interface Meta {
    enum VcodeType {
        REGISTER(1, "register"), CHANGELOGINPWD(2, "changeloginpwd"), BINDMOBILE(3, "bindmobile"), COMMON(18, "common");
    	
    	VcodeType(int code, String name) {
    		this.code = code;
    		this.name = name;
    	}
    	
        public int getCode() {
            return code;
        }
        
        public String getName() {
            return name;
        }
        
        public static VcodeType getVcodetype(String name) {
        	switch (name) {
	        	case "register": return VcodeType.REGISTER;
	        	case "changeloginpwd": return VcodeType.CHANGELOGINPWD;
	        	case "bindmobile": return VcodeType.BINDMOBILE;
	        	case "common": return VcodeType.COMMON;
	        	default: return null;
        	}
    	}
        
        private final int code;
        private final String name;
    }
    
    enum Gender {
    	// 男，女，未知
    	M(1), F(2), N(3);
    	
    	Gender(int code) { this.code = code;}
        public int getCode() {
            return code;
        }
        
        public static Gender getGender(int code) {
        	switch (code) {
	        	case 1: return Gender.M;
	        	case 2: return Gender.F;
	        	case 3: return Gender.N;
	        	default: return null;
        	}
        }
        
        public static Gender getGender(String desc) {
        	switch (desc) {
	        	case "M":
	        	case "m":
	        	case "男":
	        		return Gender.M;
	        	case "F": 
	        	case "f":
	        	case "女":
	        		return Gender.F;
	        	case "n":
	        		return Gender.N;
	        	default: return null;
        	}
        }
        
        private final int code;
    }
    
    enum MobileNextBizType {
    	ACCESS, FORGET_PWD
    }
    
    enum MobileNext {
    	LOGIN, REGISTER, CAPTCHA, ID_VERIFY, RESET_PWD,VALIDATE
		    }

	enum Status {
		CREATED,NO_PASSWORD, NORMAL, CLOSED, CHANGE_MOBILE, API_REPLACE, MOBILE_INVALID,
	}
	
	enum OtpType {
		VCODE
	}
	
	enum SmsType {
		SMS, VOICE
	}
	
	enum BindStatus {
    	BIND(1), UNBIND(0);

		private final int code;

		BindStatus(int code) {
			this.code = code;
		}

		public int getCode() {
			return code;
		}

	}

}
