package cn.caijiajia.channelcoreapi.common.datafix.bo;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;

/**
 *
 * @author xiayu
 */
@Getter
@Setter
@ApiModel("进件信息对象")
public  class UserFixInfoBO {

    /**
     * 客户姓名
     */
    private String name;

    /**
     * 手机号码
     */
    private String mobile;

    /**
     * uid
     */
    private String uid;


    /**
     * 外部用户id
     */
    private String openId;

    /**
     * 身份证号
     */
    private String idNo;

    /**
     * 渠道名
     */
    private String channel;
}