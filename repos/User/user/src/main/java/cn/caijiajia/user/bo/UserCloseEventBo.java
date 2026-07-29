package cn.caijiajia.user.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户注销（关闭）事件bo
 * @author : zds
 * @date : 2024/6/13 20:27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCloseEventBo {
	private String uid;
	private Date closeAt;
}
