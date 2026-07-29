package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.bo.QueryOneServiceConfig;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.proxy.dto.InvoiceAsyncQueryResult;
import cn.caijiajia.accountingoperation.proxy.dto.OneServiceAsyncResult;
import cn.caijiajia.oneservice.common.enums.QueryStatusEnum;
import cn.caijiajia.oneservice.common.req.api.query.ApiQueryParamReq;
import cn.caijiajia.oneservice.common.resp.CommonResp;
import cn.caijiajia.oneservice.common.resp.api.query.ApiQueryAsyncDataResp;
import cn.caijiajia.oneservice.feignclient.OneServiceApiFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * OneService API 代理类
 * 封装 OneService 异步查询接口调用
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Slf4j
@Component
public class OneServiceProxy {

    @Autowired
    private OneServiceApiFeignClient oneServiceApiFeignClient;

    @Autowired
    private Configs configs;

    /**
     * 异步查询开票信息 - 联合贷订单
     *
     * @param params 查询参数
     * @return 异步查询结果，包含 queryId
     */
    private OneServiceAsyncResult asyncQueryInvoiceForJoint(Map<String, Object> params) {
        Long apiId = Optional.ofNullable(configs.getQueryOneServiceConfig()).map(QueryOneServiceConfig::getJointApiId).orElse(null);
        return asyncQuery(apiId, params);
    }

    /**
     * 异步查询开票信息 - 非联合贷订单
     *
     * @param params 查询参数
     * @return 异步查询结果，包含 queryId
     */
    private OneServiceAsyncResult asyncQueryInvoiceForNonJoint(Map<String, Object> params) {
        Long apiId = Optional.ofNullable(configs.getQueryOneServiceConfig()).map(QueryOneServiceConfig::getNonJointApiId).orElse(null);
        return asyncQuery(apiId, params);
    }

    /**
     * 异步提交开票信息查询（联合贷 + 非联合贷）
     *
     * @param jointLoanOrders    联合贷订单号列表
     * @param nonJointLoanOrders 非联合贷订单号列表
     * @return 包含两组查询的 queryId 和 queryStatus
     */
    public InvoiceAsyncQueryResult asyncQueryInvoice(List<String> jointLoanOrders, List<String> nonJointLoanOrders) {
        InvoiceAsyncQueryResult.InvoiceAsyncQueryResultBuilder builder = InvoiceAsyncQueryResult.builder();
        String ds = LocalDate.now().minusDays(1).format(DateTimeFormatter.BASIC_ISO_DATE);

        if (jointLoanOrders != null && !jointLoanOrders.isEmpty()) {
            Map<String, Object> params = new HashMap<>();
            params.put("orderNo", jointLoanOrders);
            params.put("ds", ds);
            OneServiceAsyncResult result = asyncQueryInvoiceForJoint(params);
            builder.jointQueryId(result.getQueryId());
            builder.jointQueryStatus(result.getQueryStatus());
            builder.jointQueryMsg(result.getMsg());
        }

        if (nonJointLoanOrders != null && !nonJointLoanOrders.isEmpty()) {
            Map<String, Object> params = new HashMap<>();
            params.put("orderNo", nonJointLoanOrders);
            params.put("ds", ds);
            OneServiceAsyncResult result = asyncQueryInvoiceForNonJoint(params);
            builder.nonJointQueryId(result.getQueryId());
            builder.nonJointQueryStatus(result.getQueryStatus());
            builder.nonJointQueryMsg(result.getMsg());
        }

        return builder.build();
    }

    /**
     * 获取异步查询结果
     *
     * @param queryId 查询ID
     * @return 查询结果，包含 queryStatus
     */
    public OneServiceAsyncResult fetchData(String queryId) {
        log.debug("OneServiceProxy fetchData queryId={}", queryId);

        CommonResp<ApiQueryAsyncDataResp> response = oneServiceApiFeignClient.fetchData(queryId);
        ApiQueryAsyncDataResp data = response.getData();

        QueryStatusEnum queryStatus = null;
        if (response.getCode() != 0) {
            log.error("OneServiceProxy fetchData failed queryId={} code={} msg={}", queryId, response.getCode(), response.getMessage());
            queryStatus = QueryStatusEnum.FAIL;
        } else if (data != null && data.getQueryStatus() != null) {
            queryStatus = data.getQueryStatus();
        }

        log.debug("OneServiceProxy fetchData queryId={} queryStatus={}", queryId, queryStatus);
        return OneServiceAsyncResult.builder()
                .queryId(queryId)
                .queryStatus(queryStatus)
                .jsonData(data != null ? data.getJsonData() : null)
                .build();
    }

    /**
     * 异步提交查询
     *
     * @param apiId  API_ID
     * @param params 查询参数
     * @return 异步查询结果，包含 queryId
     */
    private OneServiceAsyncResult asyncQuery(Long apiId, Map<String, Object> params) {
        if (apiId == null) {
            log.error("OneServiceProxy asyncQuery apiId is null, please check queryOneServiceConfig");
            return OneServiceAsyncResult.builder()
                    .queryStatus(QueryStatusEnum.FAIL)
                    .build();
        }

        log.debug("OneServiceProxy asyncQuery apiId={}, params={}", apiId, params);

        ApiQueryParamReq request = new ApiQueryParamReq();
        request.setParams(params);

        CommonResp<ApiQueryAsyncDataResp> response = oneServiceApiFeignClient.async(apiId, request);
        ApiQueryAsyncDataResp data = response.getData();

        String queryId = null;
        if (response.getCode() == 0 && data != null) {
            queryId = data.getQueryId();
        } else {
            log.error("OneServiceProxy asyncQuery failed apiId={} code={} msg={}", apiId, response.getCode(), response.getMessage());
        }

        log.debug("OneServiceProxy asyncQuery apiId={} queryId={}", apiId, queryId);
        return OneServiceAsyncResult.builder()
                .queryId(queryId)
                .queryStatus(data != null ? data.getQueryStatus() : null)
                .msg(response.getMessage())
                .build();
    }
}
