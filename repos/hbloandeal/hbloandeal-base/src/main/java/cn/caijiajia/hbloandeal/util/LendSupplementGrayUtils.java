package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.hbloandeal.bo.LendV4SupplementControlBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program: hbloandeal
 * @description: 贷中补件灰度控制工具
 * @author: 郭永康
 * @create: 2022-01-28 11:48
 **/
@Slf4j
@Service
public class LendSupplementGrayUtils {

    @Autowired
    private Configs configs;


    /**
     * 借款4.0 - 前置补件是否只支持通讯录
     * 1代表仅支持通讯录（最终阶段仅支持补通讯录）
     *
     * @return Integer
     */
    public Integer getPreRiskContactSupplement(){
        LendV4SupplementControlBo controlBo = configs.getLendV4SupplementControlBo();
        if (null == controlBo){
            return 0;
        }
        return controlBo.getLendV4PreRiskContactSupplement();
    }

    /**
     * 借款4.0 - 是否支持补件后阻断
     * 0代表不支持（H5未上线，兼容客户端）
     *
     * @return Integer
     */
    public Integer getSupportRiskAndBlockSupplement(){
        LendV4SupplementControlBo controlBo = configs.getLendV4SupplementControlBo();
        if (null == controlBo){
            return 0;
        }
        return controlBo.getLendV4SupportRiskAndBlockSupplement();
    }

    /**
     * 借款4.0 - 是否支持极速借款和借款倒计时
     * (0 代表不支持，1支持)
     *
     * @return Integer
     */
    public Integer getSupportConvenientCountDown(){
        LendV4SupplementControlBo controlBo = configs.getLendV4SupplementControlBo();
        if (null == controlBo){
            return 0;
        }
        return controlBo.getLendV4SupportConvenientCountDown();
    }

    /**
     * 借款4.0 - 是否支持后置补件纯阻断
     * (0 代表不支持，1支持)
     *
     * @return Integer
     */
    public Integer getLendV4SupportPostBlock(){
        LendV4SupplementControlBo controlBo = configs.getLendV4SupplementControlBo();
        if (null == controlBo){
            return 0;
        }
        return controlBo.getLendV4SupportPostBlock();
    }

}
