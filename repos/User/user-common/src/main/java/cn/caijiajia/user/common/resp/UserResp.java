package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * 根据id查用户表信息的resp
 * @author : zds
 * @date : 2024/6/20 17:17
 */
@Data
public class UserResp {
	private Long id;
	private String uid;
	private String customerNo;
	private String name;
	private String mobile;
	private String identificationNo;
	private Date createdAt;
	private Date updatedAt;
	private String status;
}
