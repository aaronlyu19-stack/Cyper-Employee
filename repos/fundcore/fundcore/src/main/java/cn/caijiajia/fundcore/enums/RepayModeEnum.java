package cn.caijiajia.fundcore.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2021/7/14 
 * @desc 还款方式 线上or线下
 **/
@AllArgsConstructor
@Getter
public enum RepayModeEnum {
    OFFLINE,
    ONLINE;
}
