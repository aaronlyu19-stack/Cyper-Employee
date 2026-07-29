package cn.caijiajia.payment.domain.dto.account;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * AccountInfoPageableDo
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@ToString
public class AccountInfoPageableDo {


	private String accountId;
	private String accountNo;
	private AccountTypeV2Enum accountType;
	private String accountStatus;

	private Integer pageNum;
	private Integer pageSize;
	private String sort;
	private String order;

}
