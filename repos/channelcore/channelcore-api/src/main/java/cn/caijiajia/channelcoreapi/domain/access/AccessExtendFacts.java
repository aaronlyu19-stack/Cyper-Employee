package cn.caijiajia.channelcoreapi.domain.access;

import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessExtFactsReq;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 撞库扩展参数
 *
 * @author 黄士民
 * @date 2025/1/13 19:06
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AccessExtendFacts extends AccessExtFactsReq {

    /**
     * idNoMd5 身份证md5
     */
    private String idNoMd5;

    /**
     * mobileMd5手机号md5，可为空
     */
    private String mobileMd5;

    /**
     * 渠道手机号
     **/
    private String channelMobile;

    /**
     * 姓名+身份证md5
     */
    private String nameIdNoMd5;

    /**
     * 渠道身份证号
     **/
    private String channelIdNo;

    /**
     * userName用户姓名
     */
    private String userName;

    /**
     * userNameLength用户姓名长度
     */
    private String userNameLength;

    /**
     * 手机号-明文
     */
    private String mobile;

    /**
     * 身份证号-明文
     */
    private String identificationNo;

    /**
     * api撞库新版本标识
     */
    @JSONField(name = "api_appen_audit_new_version")
    private String apiAppenAuditNewVersion;

    /**
     * 撞库渠道是否来自api
     */
    @JSONField(name = "channel_check")
    private String channelCheck;

    /**
     * 渠道MD5-30天内最近一次准入撞库结果
     */
    @JSONField(name = "api_appen_audit_access_admin_lastresult30days")
    private String adminLastResult30days;

    /**
     * 渠道MD5-30天内最近一次准入撞库时间
     */
    @JSONField(name = "api_appen_audit_access_admin_lastime30days")
    private String adminLastTime30days;

    /**
     * 渠道MD5-30天内最近一次进件撞库时间
     */
    @JSONField(name = "api_appen_audit_apply_admin_lasttime30days")
    private String applyLastTime30days;

}
