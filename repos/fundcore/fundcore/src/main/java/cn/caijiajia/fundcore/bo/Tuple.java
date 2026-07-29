package cn.caijiajia.fundcore.bo;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 元组
 *
 * @Author wangjingyuan
 * @Date 2019-07-08 16:08
 * @Version 1.0
 **/
@Getter
@AllArgsConstructor
public class Tuple<L, R> {

    private L left;

    private R right;

}
