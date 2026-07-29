package cn.caijiajia.payment.controller.mgr;

import cn.caijiajia.payment.common.resp.CommonMgrResp;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeBo;
import cn.caijiajia.payment.common.req.BizCodeReq;
import cn.caijiajia.payment.common.resp.BizCodeResp;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.service.manage.BizCodeConfigService;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

@Api(value = "支付策略配置接口")
@Slf4j
@RestController
@RequestMapping("/bizcode")
@Configuration
public class BizCodeConfigController {
    @Autowired
    private PayPropertyValidator validator;
    @Autowired
    private BizCodeConfigService bizCodeConfigService;
    @Autowired
    private ModelMapper modelMapper;
    @ApiOperation(value = "支付策略配置列表查询")
    @PostMapping(value = "/list")
    public PageResp<BizCodeResp> getBizCodeConfigList(@RequestBody BizCodeReq bizCodeReq){
        Assert.notNull(bizCodeReq,"bizCodeReq 不能为空");
        BizCodeBo bizCodeBo = buildBizCodeBo(bizCodeReq);

        PageResp<BizCodeBo> bizCodeBoPageResp = bizCodeConfigService.getBizCodeConfigList(bizCodeBo);

        // 对象转换
        List<BizCodeResp> bizCodeRespList = buildBizCodeRespList(bizCodeBoPageResp.getData());

        return PageResp.<BizCodeResp>builder().pageNum(bizCodeBoPageResp.getPageNum())
                .totalPage(bizCodeBoPageResp.getTotalPage())
                .total(bizCodeBoPageResp.getTotal())
                .data(bizCodeRespList)
                .build();
    }

    @ApiOperation(value = "新增支付策略配置")
    @PostMapping(value = "/add")
    public CommonMgrResp addBizCodeConfig(@RequestBody BizCodeReq bizCodeReq){
        validateBeforeAdd(bizCodeReq);
        BizCodeBo bizCodeBo = buildBizCodeBo(bizCodeReq);
        bizCodeConfigService.addBizCodeConfig(bizCodeBo);
        return CommonMgrResp.builder().errorCode(0).success(true).build();
    }

    @ApiOperation(value = "更新支付策略配置")
    @PostMapping(value = "/update")
    public CommonMgrResp updateBizCodeConfig(@RequestBody BizCodeReq bizCodeReq){
        validateBeforeUpdate(bizCodeReq);
        BizCodeBo bizCodeBo = buildBizCodeBo(bizCodeReq);
        bizCodeConfigService.updateBizCodeConfig(bizCodeBo);
        return CommonMgrResp.builder().errorCode(0).success(true).build();
    }

    @ApiOperation(value = "获取支付策略配置详情")
    @GetMapping(value = "/detail")
    public BizCodeResp getBizCodeConfigDetail(@RequestParam(value = "bizCode")String bizCode){
        Assert.hasText(bizCode,"bizCode不能为空");
        BizCodeBo bizCodeBo = bizCodeConfigService.getBizCodeConfigDetail(bizCode);
        BizCodeResp bizCodeResp = modelMapper.map(bizCodeBo,BizCodeResp.class);
        return bizCodeResp;
    }

    private BizCodeBo buildBizCodeBo(BizCodeReq bizCodeReq){
        BizCodeBo bizCodeBo = JSON.parseObject(JSON.toJSONString(bizCodeReq),BizCodeBo.class);
        return bizCodeBo;
    }

    private BizCodeResp buildBizCodeResp(BizCodeBo bizCodeBo){
        Assert.notNull(bizCodeBo,"bizCodeBo 不能为空");
        BizCodeResp bizCodeResp = JSON.parseObject(JSON.toJSONString(bizCodeBo),BizCodeResp.class);
        return bizCodeResp;
    }

    private List<BizCodeResp> buildBizCodeRespList(List<BizCodeBo> bizCodeBoList){
        // 对象转换
        if (CollectionUtils.isEmpty(bizCodeBoList)){
            return new ArrayList<>();
        }
        List<BizCodeResp> bizCodeRespList = bizCodeBoList.stream().map(bo -> {
            BizCodeResp bizCodeResp = buildBizCodeResp(bo);
            return bizCodeResp;
        }).collect(Collectors.toList());
        return bizCodeRespList;
    }

    private void validateBeforeAdd(BizCodeReq bizCodeReq){
        validator.validate(bizCodeReq);
        Assert.hasText(bizCodeReq.getCreatedBy(),"createdBy不能为空");
    }
    private void validateBeforeUpdate(BizCodeReq bizCodeReq){
        validator.validate(bizCodeReq);
        Assert.hasText(bizCodeReq.getUpdatedBy(),"UpdatedBy不能为空");
    }


}
