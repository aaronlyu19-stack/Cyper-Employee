package cn.caijiajia.repayengine.client.configs;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.repayengine.domain.bo.common.BankCategoryConfig;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;

/**
 * @desc：TODO
 * @date：2019-07-19 18:01
 * @author：lujie
 */
@Getter
@AppConf()
public class BankConfigs {

    /**
     * 依赖资金方的配置获取不同 Docking 的不同资方 URL ，改造为 FeignClient 方式访问后废除
     */
    @ConfElement(name = "bank_proxy_conf")
    private JSONObject bankProxyConf;
}
