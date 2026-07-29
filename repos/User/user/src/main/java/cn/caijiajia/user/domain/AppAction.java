/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author Elliott
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppAction {
	
	private String cjjId;
	private String action;
	private String data;
	private Integer retriesToday;
	private Date lastActAt;

}
