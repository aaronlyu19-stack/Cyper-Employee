package cn.caijiajia.fundgwserver.handler.biz.paygw.cbspay;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwserver.dto.MessageCommonContext;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * CBS联行号数据查询请求
 * 用于查询联行号数据，支持基于lastId的分页查询
 *
 * @author CBS System
 * @date 2026-02-04
 */
public class CbsPayQueryCnapRequest extends CbsPayCommonRequest {

    private final static Logger logger = LoggerFactory.getLogger(CbsPayQueryCnapRequest.class);

    @Override
    protected JSONObject buildRequestBody(GateWayMessageRequest req, MessageCommonContext context) {
        if (Objects.isNull(req) || StringUtils.isBlank(req.getMessageBody())) {
            return null;
        }

        String messageBody = req.getMessageBody();
        JSONObject messageBodyJson = JSONObject.parseObject(messageBody);

        // 构建请求参数
        JSONObject requestBody = new JSONObject();

        // lastId: 本地库中最大的联行号ID，首次查询传0
        // 返回结果不包含该ID
        Long lastId = messageBodyJson.getLong("lastId");
        if (Objects.isNull(lastId)) {
            lastId = 0L;
        }
        requestBody.put("lastId", lastId);

        // limit: 本次希望同步的条数
        // 小于0按0处理，不传默认1000，大于10000按10000处理
        Integer limit = messageBodyJson.getInteger("limit");
        if (Objects.isNull(limit)) {
            limit = 1000;
        } else if (limit < 0) {
            limit = 0;
        } else if (limit > 10000) {
            limit = 10000;
        }
        requestBody.put("limit", limit);

        logger.info("CbsPayQueryCnapRequest buildRequestBody lastId={}, limit={}, rq={}",
                    lastId, limit, requestBody.toJSONString());

        return requestBody;
    }
}
