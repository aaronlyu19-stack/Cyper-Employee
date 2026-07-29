package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author MJC
 * @create 2022/6/16
 * @desc 授信配置
 **/
@Getter
@AppConf
public class CreditConfigs {

    @ConfElement(name = "fundcore_dyccb_credit_able_start_date")
    private String dyccbCreditAbleStartDate;


    @ConfElement(name = "fundcore_stand_recon_credit_limit_banks")
    private List<String> reconCreditLimitBanks = new ArrayList<>();

    @ConfElement(name = "fundcore_stand_dybank_lend_check")
    private Boolean dyBankLendCheck = true;


    @ConfElement(name = "fundcore_stand_out_credit_limit_banks")
    private List<String> outCreditLimitBanks = new ArrayList<>();

    /**
     * 忽略授信许可结果去授信,在列表中的资方，撞库不通过也推送授信
     */
    @ConfElement(name = "fundcore_ignore_credit_access_gray_bank_list")
    private List<String> ignoreCreditAccessGrayBankList = new ArrayList<>();
}
