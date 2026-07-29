package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.req.ProtocolParamReq;
import cn.caijiajia.bankgateway.common.resp.ProtocolParamResp;
import cn.caijiajia.fundcore.service.FundConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "fundconfig交互接口")
public class FundConfigController {

    @Autowired
    private FundConfigService fundConfigService;

    /**
     * 查询协议参数
     * 根据资金配置中心数据，加工返回协议系统所需的参数值
     *
     * @param req 协议参数查询请求
     * @return 协议参数响应
     */
    @RequestMapping(value = "/queryProtocolParams", method = RequestMethod.POST)
    @ApiOperation("查询协议参数")
    public ProtocolParamResp queryProtocolParams(@RequestBody ProtocolParamReq req) {
        if (StringUtils.isBlank(req.getBank()) || StringUtils.isBlank(req.getAssetId())) {
            return null;
        }
        return fundConfigService.queryProtocolParams(req);
    }
}
