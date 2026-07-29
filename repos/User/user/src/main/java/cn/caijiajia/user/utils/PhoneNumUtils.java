/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Elliott
 *
 */
public class PhoneNumUtils {

	public static boolean validateMobile(String mobile, String mobileRegex) {
        Pattern mobilePattern = Pattern.compile(mobileRegex);
		Matcher matcher = mobilePattern.matcher(mobile);
        if (!matcher.find()) {
        	return false;
        }
        return true;
	}
}
