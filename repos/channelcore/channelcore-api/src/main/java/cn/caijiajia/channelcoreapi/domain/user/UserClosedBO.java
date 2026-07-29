package cn.caijiajia.channelcoreapi.domain.user;

import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * 用户注销通知
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class UserClosedBO extends BaseNotifyBO {
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 注销时间
     */
    private Date closedTime;
}    