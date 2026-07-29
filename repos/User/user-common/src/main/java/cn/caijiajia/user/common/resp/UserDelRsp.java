package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * personas的UserDelRsp
 */
@Data
public class UserDelRsp {
	private Long id;

	private String uid;

	private String operatorUid;

	private Date registerAt;

	private Date createdAt;

	private Date updatedAt;

}