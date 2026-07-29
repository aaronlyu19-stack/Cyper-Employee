package cn.caijiajia.user.configuration;

import lombok.Data;

/**
 * @author : zds
 * @date : 2023/4/9 下午 5:48
 */
@Data
public class AvatarUserConfig {
	private String bucketName = "lattebank-static-yonghu-sit";
	private String url = "https://avatar.sit.huanbeipic.com/";
	private Integer rollBack = 0;

}
