package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author : zds
 * @date : 2024/1/10 17:48
 */
@Data
public class CandidateAvatarList {
	private List<Map<String, String>> avatarList = new ArrayList<>();
}
