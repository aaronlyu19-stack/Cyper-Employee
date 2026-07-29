package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

@Getter
@AppConf
public class BankSpiConfigs {

    @ConfElement(name = "personal_daily_amount_limit")
    private Integer amountLimit = 1000000000;
}
