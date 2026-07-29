package cn.caijiajia.repayfront.controller;

import cn.caijiajia.featurestore.common.req.query.FeatureMigrateQuery;
import cn.caijiajia.featurestore.common.resp.FeatureMigrateQueryResp;
import cn.caijiajia.featurestore.common.resp.ResultDto;
import cn.caijiajia.featurestore.feignclient.FeatureOpenApiFeignClient;
import cn.caijiajia.repayfront.common.req.feature.FeatureQueryReq;
import cn.caijiajia.repayfront.common.resp.feature.FeatureQueryResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * Feature 管理控制器
 *
 * @author repayfront-dev
 * @since 2026-03-04
 */
@Slf4j
@RestController
@RequestMapping("/feature")
public class FeatureController {

    @Resource
    private FeatureOpenApiFeignClient featureOpenApiFeignClient;

    /**
     * 查询特征列表
     *
     * @param req 查询请求
     * @return 特征列表
     */
    @PostMapping("/pageListFeature")
    public FeatureQueryResp pageListFeature(@Valid @RequestBody FeatureQueryReq req) {
        log.info("查询特征列表，请求参数：searchText={}, searchType={}, pageNum={}, pageSize={}",
                req.getSearchText(), req.getSearchType(), req.getPageNum(), req.getPageSize());

        try {
            // 构建请求参数
            FeatureMigrateQuery query = new FeatureMigrateQuery();
            query.setSearchText(req.getSearchText());
            query.setSearchType(req.getSearchType());
            query.setPageNum(req.getPageNum());
            query.setPageSize(req.getPageSize());

            // 调用 Feature 服务
            final ResultDto<FeatureMigrateQueryResp> featureMigrateQueryRespResultDto = featureOpenApiFeignClient.listFeature(query);

            log.info("调用 Feature 服务成功，result={}", featureMigrateQueryRespResultDto);

            // 提取并转换响应结果
            if (featureMigrateQueryRespResultDto != null && featureMigrateQueryRespResultDto.isSuccess()) {
                FeatureMigrateQueryResp data = featureMigrateQueryRespResultDto.getData();
                if (data != null && data.getList() != null) {
                    List<FeatureQueryResp.FeatureMeta> featureList = data.getList().stream()
                            .map(meta -> FeatureQueryResp.FeatureMeta.builder()
                                    .featureKey(meta.getFeatureKey())
                                    .featureType(meta.getFeatureType())
                                    .featureName(meta.getFeatureName())
                                    .domainCode(meta.getDomainCode())
                                    .sourceType(meta.getSourceType())
                                    .featureCode(meta.getFeatureCode())
                                    .desc(meta.getDesc())
                                    .aliasKey(meta.getAliasKey())
                                    .groupCode(meta.getGroupCode())
                                    .build())
                            .collect(java.util.stream.Collectors.toList());

                    return FeatureQueryResp.builder()
                            .list(featureList)
                            .total(data.getTotal())
                            .build();
                }
            }

            // 失败或无数据时返回空结果
            return FeatureQueryResp.builder()
                    .list(java.util.Collections.emptyList())
                    .total(0L)
                    .build();

        } catch (Exception e) {
            log.error("调用 Feature 服务失败，searchText={}, searchType={}",
                    req.getSearchText(), req.getSearchType(), e);
            // 返回空结果
            return FeatureQueryResp.builder()
                    .list(java.util.Collections.emptyList())
                    .total(0L)
                    .build();
        }
    }
}