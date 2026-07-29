package cn.caijiajia.repayengineapi.controller;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.api.req.RepayRecordReq;
import cn.caijiajia.repayengine.common.api.resp.RepayRecordResp;
import cn.caijiajia.repayengine.common.api.vo.RepayRecordVo;
import cn.caijiajia.repayengineapi.api.RepayManageApiService;
import cn.caijiajia.repayengineapi.bo.RepayRecordBo;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jodd.util.StringUtil;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

import static cn.caijiajia.repayengine.common.enums.ErrorCode.REPAY_MANAGE_PARAM_ERROR;

/**
 * 还款管理
 * @description: 还款管理
 * @author: wuqingwu
 * @create: 2024/09/06 10:35
 */
@RestController
@RequestMapping("/repay")
@Api("数据管理界面相关操作")
public class RepayManageApiController {

    @Autowired
    private RepayManageApiService repayManageApiService;

    /**
     * 分页查询还款记录
     * @param req 请求对象
     * @return 还款记录
     */
    @ApiOperation("获取还款申请记录")
    @PostMapping("/queryRepayRecord")
    public RepayRecordResp queryRepayRecord(@RequestBody RepayRecordReq req) {
        RepayRecordBo repayRecordBo = RepayMapping.INSTANCE.convertRepayRecordBo(req);
        if (StringUtil.isAllBlank(req.getUid(), req.getBizSerial())) {
            throw  new CjjServerException(REPAY_MANAGE_PARAM_ERROR.getCode(),REPAY_MANAGE_PARAM_ERROR.getMsg());
        }
        PagingResult<RepayRecordVo> pagingResult = repayManageApiService.queryRepayRecord(repayRecordBo);
        return RepayMapping.INSTANCE.convertRepayRecordResp(pagingResult);
    }

}
