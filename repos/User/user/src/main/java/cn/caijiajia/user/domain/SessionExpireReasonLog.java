package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * session失效原因流水表
 */
@Data
public class SessionExpireReasonLog {
    /**
    * 主键id
    */
    private Long id;

    /**
    * 用户UID
    */
    private String uid;

    /**
    * 设备号
    */
    private String cjjId;

    /**
    * 小程序open_id
    */
    private String openId;

    /**
    * 失效码：[1：异设备登录（落数时机：B设备登录时，给A设备记一条） 、2：长session过期（落数时机：验证长session的时候） 、3：用户注销（落数时机：用户注销的时候） 、4：修改手机号（落数时机：修改手机号审核通过，给新手机号原来的uid记一条） 、5：主动退出（落数时机：主动退出的时候） 、6：易投诉用户强退（落数时机：经营计划调用的时候）]
    */
    private String expireCode;

    /**
    * 失效信息（异设备登录、长session过期、用户注销、修改手机号（手机号被占用）、主动退出、易投诉用户强退）
    */
    private String expireInfo;

    /**
    * 对应渠道request_channel（hb、weapp、hb_pay、hb_cash等）
    */
    private String requestChannel;

    /**
    * 内部版本号
    */
    private String innerAppVersion;

    /**
    * 系统版本号
    */
    private String osVersion;

    /**
    * 设备名称（i ：IOS，a：安卓）
    */
    private String osName;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 更新时间
    */
    private Date updatedAt;
}