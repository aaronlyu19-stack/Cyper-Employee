package cn.caijiajia.channelcore.difference.fql.service.web;

import cn.caijiajia.channelcore.difference.fql.constants.ResCode;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.FqlResponseWrapper;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 *
 * @author wangtaotao
 * @date 2022/12/13
 */
@Service
public class FqlResponseService {

    /**
     * 构建响应对象,无output
     *
     * @param resCode
     * @param message
     * @return
     */
    public FqlResponseWrapper buildResponse(ResCode resCode, String message) {
        return FqlResponseWrapper.builder()
                .result(resCode.getCode())
                .res_info(message)
                .build();
    }

    /**
     * 构建响应对象,有output
     *
     * @param resCode
     * @param message
     * @param output
     * @return
     */
    public FqlResponseWrapper buildResponse(ResCode resCode, String message, String output ) {
        return FqlResponseWrapper.builder()
                .result(resCode.getCode())
                .res_info(message)
                .result_rows(StringUtils.isNotBlank(output)?JSON.parseObject(output):null)
                .build();
    }

}
