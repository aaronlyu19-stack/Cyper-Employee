package cn.caijiajia.payment.controller;

import cn.caijiajia.payment.common.req.CbsQueryRequest;
import cn.caijiajia.payment.common.resp.CbsCnapsInfoVO;
import cn.caijiajia.payment.common.resp.CbsQueryResponse;
import cn.caijiajia.payment.service.cbs.CbsQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * CBS联行号查询接口
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Slf4j
@RestController
@RequestMapping("/api/cbs/cnaps")
public class CbsController {

    @Autowired
    private CbsQueryService cbsQueryService;

    /**
     * 查询联行号数据
     * 支持基于lastId的分页查询，每次返回指定数量的联行号记录
     *
     * @param request 查询请求，包含lastId和limit参数
     * @return 查询响应，包含联行号数据列表
     */
    @PostMapping("/query")
    public CbsQueryResponse query(@Valid @RequestBody CbsQueryRequest request) {
        // 查询数据
        List<CbsCnapsInfoVO> dataList = cbsQueryService.queryByLastId(request);

        // 返回成功响应
        return CbsQueryResponse.success(dataList);
    }
}
