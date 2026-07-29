package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;

/**
 * @author : majunchi 
 * create at:  2022/11/15  10:59
 * @description: 浦发配置
 * */
@Getter
@AppConf
public class SpdBankConfigs {

    /**
     * 浦发销账文件配置
     */
    @ConfElement(name = "fundcore_spdbank_payment_file_conf")
    private List<String> spdBankPaymentFileConf = new ArrayList<>();

    /**
     * 浦发银行编码配置
     */
    @ConfElement(name = "fundcore_spdbank_card_bank_no")
    private Map<String, String> spdBankCardBankNo = new HashMap<>();

    /**
     * 浦发银行编码配置
     */
    @ConfElement(name = "fundcore_spdbank_card_bank_name")
    private Map<String, String> spdBankCardBankName = new HashMap<>();

}
