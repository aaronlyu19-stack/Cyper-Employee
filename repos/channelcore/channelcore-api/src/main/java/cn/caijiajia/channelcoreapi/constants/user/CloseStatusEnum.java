package cn.caijiajia.channelcoreapi.constants.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.assertj.core.util.Lists;

import java.util.List;
/**
 * 用户注销状态枚举
 * @author xiayu
 */

@Getter
@AllArgsConstructor
public enum CloseStatusEnum {

	PROCESSING("提交处理中"),
	SUCCESS     ("注销成功"),
	FAIL     ("注销失败");

    private String desc;

	
}
