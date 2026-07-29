package cn.caijiajia.payment.controller.mgr;

import cn.caijiajia.payment.common.resp.CommonMgrResp;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelBo;
import cn.caijiajia.payment.common.req.PayChannelBatchReq;
import cn.caijiajia.payment.common.resp.MerchantResp;
import cn.caijiajia.payment.common.resp.PayChannelResp;
import cn.caijiajia.payment.service.manage.PayChannelConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Api(value = "支付渠道管理接口")
@Slf4j
@RestController
@RequestMapping("/payChannel")
@Validated
public class PayChannelConfigController {

    @Autowired
    private PayChannelConfigService payChannelConfigService;
    @Autowired
    private ModelMapper modelMapper;
    /**
     * 获取所有的已经启用的支付渠道列表信息
     * @return
     */
    @ApiOperation(value = "支付渠道列表查询")
    @GetMapping
    public List<PayChannelResp> getEnabledPayChannelList(){
        List<PayChannelBo> payChannelBoList = payChannelConfigService.getEnabledPayChannelList();
        return buildPayChannelRespList(payChannelBoList);
    }

    /**
     * 全量更新支付渠道的名称和编码
     * @return
     */
    @ApiOperation(value = "更新支付渠道的名称和编码")
    @PutMapping
    public CommonMgrResp putPayChannel(@RequestBody @Valid PayChannelBatchReq payChannelUpdateReq){
        Assert.hasText(payChannelUpdateReq.getUpdatedBy(),"updatedBy不能为空");
        List<PayChannelBo> payChannelBoList = buildPayChannelBoList(payChannelUpdateReq);
        payChannelConfigService.putPayChannel(payChannelBoList,payChannelUpdateReq.getUpdatedBy());
        return CommonMgrResp.builder().errorCode(0).success(true).build();

    }


    private List<PayChannelBo> buildPayChannelBoList(PayChannelBatchReq payChannelUpdateReq){
        if (CollectionUtils.isEmpty(payChannelUpdateReq.getPayChannelReqs())){
            return new ArrayList<>();
        }
        List<PayChannelBo> payChannelBoList = payChannelUpdateReq.getPayChannelReqs().stream().map(payChannelReq -> {
            PayChannelBo payChannelBo = modelMapper.map(payChannelReq,PayChannelBo.class);
            return payChannelBo;
        }).collect(Collectors.toList());
        return payChannelBoList;
    }

    private List<PayChannelResp> buildPayChannelRespList(List<PayChannelBo> payChannelBoList){
        if (CollectionUtils.isEmpty(payChannelBoList)){
            return new ArrayList<>();
        }
        List<PayChannelResp> payChannelRespList = new ArrayList<>(payChannelBoList.size());
        payChannelBoList.forEach(payChannelBo -> {
            PayChannelResp payChannelResp = modelMapper.map(payChannelBo,PayChannelResp.class);

            if (!Objects.isNull(payChannelBo.getPayChannel())) {
                payChannelResp.setPayChannelCode(payChannelBo.getPayChannel().name());
            }

            if (CollectionUtils.isEmpty(payChannelBo.getMerchantList())){
                payChannelRespList.add(payChannelResp);
                return;
            }
            List<MerchantResp>  merchantRespList = payChannelBo.getMerchantList().stream().map(merchantBo -> {
                MerchantResp merchantResp = new MerchantResp();
                BeanUtils.copyProperties(merchantBo,merchantResp);
                return merchantResp;
            }).collect(Collectors.toList());
            payChannelResp.setMerchantList(merchantRespList);
            payChannelRespList.add(payChannelResp);
        });
        return payChannelRespList;
    }
}
