package cn.caijiajia.channelcore.service.bo.user;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class UserBO extends AbstractSerializable{
	private static final long serialVersionUID = 6633509819720498229L;
	/** 还呗UID **/
	private String uid;
	/** 注册手机号 **/
	private String mobile;
	@Builder.Default
	/** 实名手机号变更 **/
	private Boolean realNameMobileChannge = Boolean.FALSE;
}
