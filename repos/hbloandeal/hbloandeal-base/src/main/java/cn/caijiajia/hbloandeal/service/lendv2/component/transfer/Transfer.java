package cn.caijiajia.hbloandeal.service.lendv2.component.transfer;

/**
 * Transfer - transfer
 *
 * @author: huang_jiangling
 * @date: 2019/10/28
 **/
public interface Transfer<From, To> {

    /**
     * 数据类型转换：from->to
     *
     * @param from 被转换的数据类型；
     * @return 转换成的数据类型；
     */
    To transfer(From from);
}
