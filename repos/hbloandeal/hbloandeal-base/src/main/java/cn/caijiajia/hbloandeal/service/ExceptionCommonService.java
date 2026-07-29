package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import org.springframework.stereotype.Service;

@Service
public class ExceptionCommonService {

    /**
     * 调用魔方接口，code返回非200，均按照异常处理
     */
    public void dealMagicResp(CommonResponseV2 response) {
        if (null != response && null != response.getCode()) {
            if (response.getCode() != 200) {
                throw new CjjClientException();
            }
        }
    }

    /**
     * 判断调用魔方接口，code返回是否为200
     */
    public Boolean isMagicRespCommon(CommonResponseV2 response) {
        if (null != response && null != response.getCode()) {
            if (response.getCode() == 200) {
                return true;
            }
        }
        return false;
    }



}
