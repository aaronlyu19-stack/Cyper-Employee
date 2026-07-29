package cn.caijiajia.user.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author luzhenyu
 * @date 2020/02/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeixinUserInfoResp {
    private Integer id;

    private String openId;

    private String unionId;

    private String uid;

    private String userInfo;

    private Date createdAt;

    private Date updatedAt;

    private Date bindAt;

    private Boolean bindStatus;
}
