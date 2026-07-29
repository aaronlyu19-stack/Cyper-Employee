package cn.caijiajia.user.common.resp;

import cn.caijiajia.user.common.constant.Meta;
import lombok.Data;

import java.util.Date;

/**
 * @author : zds
 * @date : 2025/4/23 19:16
 */
@Data
public class UserV2 {
	private String uid;
	private String mobile;
	private String nickname;
	private String gender;
	private String province;
	private String city;
	private String avatar;
	private String signature;
	private Date createdAt;
	private Date updatedAt;
	private String fromAppName;
	private String referer;
	private Meta.Status status;
	private String firstCjjId;
	private Integer brPaySetFlag;
	private String email;
	private Date registerAt;
	private Date closeAt;
}
