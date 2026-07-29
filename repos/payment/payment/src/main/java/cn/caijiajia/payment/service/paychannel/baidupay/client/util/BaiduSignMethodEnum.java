package cn.caijiajia.payment.service.paychannel.baidupay.client.util;

import lombok.Getter;

/**
 * @Author: YantaoSha
 * @Description:
 * @Date: Created in 上午10:51 2018/3/23
 */
public enum BaiduSignMethodEnum {
    /**
     * BaiduSignMethodEnum
     */
    MD5("1"),SHA1("2");

    @Getter
    private String code;

    BaiduSignMethodEnum(String code){
        this.code = code;
    }
}
