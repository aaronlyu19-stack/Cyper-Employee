package cn.caijiajia.fundcore.enums;

import cn.caijiajia.loanutil.enums.FundPayWay;
import lombok.Getter;

/**
 * 支持银行枚举类，BankEnum的替代类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 15:18
 * @Version 1.0
 **/
//TODO:这个枚举应该可以直接用配置项替换
@Getter
public enum BankSupportEnum {

    YUECAI("", FundPayWay.SUPER_NET, "粤财信托"),
    YUECAI_V2("", FundPayWay.SUPER_NET, "粤财信托"),
    DEFAULT("", FundPayWay.SUPER_NET, "默认银行提供默认方法的一些配置"),
    XWYH("", FundPayWay.SUPER_NET, "新网银行"),
    AIBANK("", FundPayWay.SUPER_NET, "百信银行"),
    MUCFC("", FundPayWay.SUPER_NET, "招联消金"),
    FUQICBHB("", FundPayWay.SUPER_NET, "渤海福琪"),
    BOBANK("", FundPayWay.SUPER_NET, "蓝海银行"),
    ZBANK("", FundPayWay.SUPER_NET, "众邦银行"),
    JMX("fundCoreService", FundPayWay.SUPER_NET, "金美信信托"),
    CITICCFC("", FundPayWay.SUPER_NET, "中信消金"),
    FUMIN("",FundPayWay.SUPER_NET,"富民银行"),
    SDICTKTRUST("", FundPayWay.SUPER_NET, "国投泰康信托"),
    JDGOLDBAR("", FundPayWay.SUPER_NET, "京东金条");

    private String implClass;
    private FundPayWay netWay;
    private String bankName;

    BankSupportEnum(String implClass, FundPayWay netWay, String bankName) {
        this.implClass = implClass;
        this.netWay = netWay;
        this.bankName = bankName;
    }
}
