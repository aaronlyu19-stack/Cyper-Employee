package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
/**
 * 调用进件中心进行补件服务类
 *
 * @author gyk
 * @date 2024/7/24 5:18 PM
 */
@Service
@Slf4j
public class SupplementApplyCenterService {


    /**
     * 初始化客户请求对象
     *
     * @param uid       用户唯一标识
     * @param scene     用户唯一标识
     * @param bizSerial 业务流水
     * @return 返回初始化后的客户请求对象
     */
    public CustomerReq initCustomerReq(String uid, String scene, String bizSerial) {
        // 创建一个空的CustomerReq对象
        CustomerReq customerReq = CustomerReq.builder().build();
        // 设置用户ID
        customerReq.setUid(uid);
        // 设置渠道信息
        customerReq.setChannel(getChannel());
        // 设置场景标识为借贷补充
        customerReq.setScene(scene);
        // 设置业务序列号
        customerReq.setBizSerial(bizSerial);
        return customerReq;
    }

    /**
     * 获取请求渠道信息
     * <p>
     * 本方法会尝试从线程局部变量中获取请求渠道信息。如果该信息为空或不存在，
     * 则默认返回"hb"作为请求渠道。
     *
     * @return 返回请求渠道字符串。如果渠道信息不存在，则返回默认值"hb"。
     */
    public String getChannel() {
        // 尝试从线程局部变量获取请求渠道
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        // 如果请求渠道为空或为空字符串，则返回默认渠道"hb"
        if (StringUtil.isNullOrEmpty(requestChannel)) {
            return HbloandealConstants.DEFAULT_CHANNEL;
        }
        // 返回获取到的请求渠道
        return requestChannel;
    }
}





