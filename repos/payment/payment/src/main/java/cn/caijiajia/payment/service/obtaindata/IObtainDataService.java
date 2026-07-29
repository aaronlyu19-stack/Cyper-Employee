package cn.caijiajia.payment.service.obtaindata;

import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import com.alibaba.fastjson.JSONObject;

/**
 * 体系取数
 **/
public interface IObtainDataService {

    /**
     * 体系化取数
     *
     * @param payChannel
     * @param bizTypeEnumV2
     * @param processObject
     * @return
     */
    JSONObject obtainDate(String payChannel, BizTypeEnumV2 bizTypeEnumV2, Object processObject);

}
