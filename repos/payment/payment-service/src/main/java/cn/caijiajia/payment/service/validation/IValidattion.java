package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;

public interface IValidattion {

	/**
	 * 验卡-订单表
	 *
	 * @param form
	 * @return
	 */
	ValidationResult validateCardV2(CardValidationRequestForm form);

	/**
	 * 协议预绑卡，订单表
	 *
	 * @param form
	 * @return
	 */
	ValidationResult preValidationCardV2(CardValidationRequestForm form);

	/**
	 * 协议确认绑卡,订单表
	 *
	 * @param form
	 * @return
	 */
	ValidationResult resumeValidationCardV2(CardValidationRequestForm form);

}
