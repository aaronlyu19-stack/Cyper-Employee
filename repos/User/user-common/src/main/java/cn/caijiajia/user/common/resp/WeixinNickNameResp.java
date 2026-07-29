package cn.caijiajia.user.common.resp;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author : zds
 * @date : 2024/1/16 17:41
 */
@Data
public class WeixinNickNameResp {
	private List<WeixinNickName> list = new ArrayList<>();

	@Data
	@EqualsAndHashCode
	public static class WeixinNickName {

		private String nickName;
		private Date createdAt;
	}
}
