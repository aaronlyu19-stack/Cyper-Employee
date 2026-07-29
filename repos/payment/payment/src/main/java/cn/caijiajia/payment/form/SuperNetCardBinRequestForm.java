/*
  Caijiajia confidential

  Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.

  No parts of this file may be reproduced or transmitted in any form or by any means,
  electronic, mechanical, photocopying, recording, or otherwise, without prior written
  permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.form;


import javax.validation.constraints.NotBlank;

/**
 *信用卡绑定校验
 */
public class SuperNetCardBinRequestForm {


	/**
	 * 卡号
	 */
	@NotBlank
	private String cardNo;

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
}
