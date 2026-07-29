package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;

import java.util.List;

/**
 * <pre>
 * 撞库记录相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/28
 */
public interface IAccessLogService {

    /**
     * 根据身份证号查询渠道撞库记录
     *
     * @param md5     撞库md5
     * @param channel 渠道
     * @return
     */
    List<AccessLog> queryAccessLogByMd5(String md5, String channel);

    /**
     * @param type       撞库类型
     * @param accessInBo 撞库对象
     * @param hasAccess  是否撞库成功
     * @param extInfo    扩展成功
     */
    AccessLog saveAccessLog(List<String> type, AccessInBo accessInBo, Boolean hasAccess, String extInfo, String message);

    /**
     * 判断是否拒绝撞库重复请求
     * 通过MD5和渠道信息检查是否在最近一段时间内有过拒绝的访问记录
     *
     * @param md5    客户端请求的MD5值
     * @param channel    渠道信息
     * @return 如果在最近一段时间内有过拒绝的访问记录，则返回true，否则返回false
     */
    Boolean judgeRejectAccessRepeat(String md5, String channel);
}
