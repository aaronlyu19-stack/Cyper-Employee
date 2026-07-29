package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * personas注册的响应（比CustomerInfoRes 多一个createdAt字段）
 * @author : zds
 * @date : 2024/6/20 14:01
 */
@Data
public class CustomerInfoResp {
	private String uid;
	private String customerNo;
	private String mobile;
	private String name;
	private String identificationNo;
	private String status;
	private Date createdAt;
}
