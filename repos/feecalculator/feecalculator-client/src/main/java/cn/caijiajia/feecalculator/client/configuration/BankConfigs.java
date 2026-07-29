package cn.caijiajia.feecalculator.client.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;

/**
 * @desc：
 * @date：2019-06-25 17:53
 * @author：lujie
 */
@Getter
@AppConf()
public class BankConfigs {

    @ConfElement(name = "bank_proxy_conf")
    private JSONObject bankProxyConf;
}
