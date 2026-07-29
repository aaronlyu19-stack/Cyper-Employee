package cn.caijiajia.customercenter.base.service;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 开关相关服务
 *
 * @author: 黄昊
 * @date: 2024/12/16 5:05 PM
 */
@Service
public class SwitchConfigService {

    @Resource
    private SwitchContext switchContext;

    @Resource
    private CommonConfigs configs;

    private static final String SAVE_FROM_PERSONAS = "SAVE_FROM_PERSONAS";

    private static final String QUERY_CUSTOMER_DATA = "QUERY_CUSTOMER_DATA";

    private static final String DIVISION_CODE_SWITCH="DIVISION_CODE_SWITCH";


    /**
     * 客户号创建查询切换
     *
     * @return true查询客户中心/false查询personas
     */
    public Boolean customerNoCreateQuerySwitch() {
        return BooleanUtils.isTrue(configs.getCustomerNoSwitch().get(QUERY_CUSTOMER_DATA));
    }

    /**
     * 客户号生成保存开关
     * @param uid 用户uid
     * @return true 打开 false 关闭
     */
    public Boolean customerNoSaveSwitch(String uid){
        if (StringUtils.isBlank(ParameterThreadLocal.getUid())) {
            ParameterThreadLocal.setUid(uid);
        }
        return BooleanUtils.isTrue(configs.getCustomerNoSwitch().get(SAVE_FROM_PERSONAS));
    }

    /**
     *
     * @return 客户中心省市区行政编码切换开关
     */
    public Boolean divisionCodeSwitch() {
        return BooleanUtils.isTrue(configs.getCustomerNoSwitch().get(DIVISION_CODE_SWITCH));
    }

    /**
     * 数禾客户中心注销执行灰度开关
     *
     * @param uid 用户uid
     * @return true 开， false 关
     */
    public Boolean customerCloseSwitch(String uid) {
        if(configs.getIsCqxdOrZhx() == 1){
            return true;
        }
        String p_u = ParameterThreadLocal.getUid();
        if (StringUtils.isNotBlank(uid)) {
            // 使用当前uid设置p_u
            ParameterThreadLocal.setUid(uid);
        }
        boolean b = configs.getCustomerCloseGrayConfig() == 1;
        ParameterThreadLocal.setUid(p_u);
        return b;
    }
}
