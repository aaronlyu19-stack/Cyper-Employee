package cn.caijiajia.repayfront.common.req;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款提交校验
 *
 * @author baizhaojun
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还款检查请求")
public class RepaymentCheckReq implements ILogExtend {
    /**
     * uid
     */
    @ApiModelProperty(name = "UID", required = true)
    private String uid;

    /**
     * 请求待还款的订单信息
     */
    @ApiModelProperty(name = "请求待还款的订单信息", required = true)
    private List<RepayOrderVo> repayOrderVoList;

    /**
     * 还款方式
     * AO_OFFLINE (数禾)线下还款
     */
    @ApiModelProperty(name = "还款方式", example = "AO_OFFLINE", notes = "目前支持(数禾)线下还款方式")
    private RepayWay repayWay;

    @ApiModelProperty("流水号，用于埋点日志")
    private String bizSerial;
    @ApiModelProperty("场景码，用于埋点日志")
    private String sceneCode;

    @ApiModelProperty("资产方请求来源,参数值需和channelcore负责人约定,禁止随意传值")
    private String assetSourceChannel;

    @ApiModelProperty("轻资产订单是否查询缓存,app账单页提速优化添加,默认false,如需传true需与接口负责人确认")
    private Boolean queryCache;

    @ApiModelProperty("是否by订单号查询还享花订单信息")
    private Boolean queryEpByOrderNo = false;


    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> extend = Maps.newHashMap();
        String uid = null;
        String assetId = null;
        List<RepayOrderVo> repayOrderVoList = getRepayOrderVoList();
        if (!CollectionUtils.isEmpty(repayOrderVoList)) {
            Set<String> uidSet = repayOrderVoList.stream().map(repayOrderVo -> repayOrderVo.getUid()).collect(Collectors.toSet());
            uid = StringUtils.join(uidSet.toArray(), ",");
            Set<String> assetIdSet = repayOrderVoList.stream().map(repayOrderVo -> repayOrderVo.getAssetId()).filter(Objects::nonNull).collect(Collectors.toSet());
            assetId = StringUtils.join(assetIdSet.toArray(), ",");
        }
        extend.put("uid", uid);
        extend.put("date", new Date());
        extend.put("asstId", assetId);
        return extend;
    }
}
