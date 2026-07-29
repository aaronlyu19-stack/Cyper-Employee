/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Elliott
 *
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VerifyIdResp {
	
	/**
	 * 成功验证后自动发送动码的动码序列号
	 */
	private String seqNo;
	private Integer vcodeLen;

}
