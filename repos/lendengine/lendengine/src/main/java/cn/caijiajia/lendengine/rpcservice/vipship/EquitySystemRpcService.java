package cn.caijiajia.lendengine.rpcservice.vipship;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.vipship.po.EquityCreateInput;
import cn.caijiajia.lendengine.rpcservice.vipship.po.EquityCreateResult;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.vipship.common.constant.VipProductClassEnum;
import cn.caijiajia.vipship.common.req.VipEquityCardOrderCancelReq;
import cn.caijiajia.vipship.common.req.VipTyingOpenReq;
import cn.caijiajia.vipship.common.resp.VIPResultDescResp;
import cn.caijiajia.vipship.feignclient.VipEquityCardOrderFeignClient;
import cn.caijiajia.vipship.feignclient.VipTyingFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 权益系统远程调用服务
 *
 * @author 付晓飞
 * @date 2025/6/7 10:56
 */
@Slf4j
@Service
public class EquitySystemRpcService {

    private final String EQUITY_TYING_SCENE = "LOAN";
    private final String EQUITY_TYING_CHANNEL = "APP_NEW";

    // 价值会员产品
    public final static String FEE_PACKAGE_PRODUCT_CLASS = VipProductClassEnum.FEE_PACKAGE.name();

    @Autowired
    private VipTyingFeignClient vipTyingFeignClient;

    @Autowired
    private VipEquityCardOrderFeignClient vipEquityCardOrderFeignClient;

    /**
     * 创建权益订单
     *
     * @param equityInfo 权益信息
     * @return 创建结果
     */
    public EquityCreateResult createEquityOrder(EquityCreateInput equityInfo) {
        VipTyingOpenReq vipTyingOpenReq = buildVipTyingOpenReq(equityInfo);
        VIPResultDescResp resp = vipTyingFeignClient.vipTyingOpen(vipTyingOpenReq);
        if (resp == null || StringUtils.isBlank(resp.getOrderNo())) {
            // 权益生成失败
            LELog.warn(log, null, () -> LogPayLoad.of("权益生成失败，结果为空", equityInfo.getBizSerial(), equityInfo.getUid()));
            throw ExceptionUtils.newClientException(ErrorRspCode.EQUITY_CREATE_ERROR);
        }
        return EquityCreateResult.builder().equityTitle(resp.getTitle())
                .equityAmount(resp.getOrderAmount())
                .equityDesc(resp.getDesc())
                .equityOrderNo(resp.getOrderNo())
                .equityProductCode(resp.getProductCode())
                .equityProductClass(resp.getProductClass())
                .build();
    }

    /**
     * 是否权益产品
     * @param vipProductClass   vip产品类型
     * @return  true:是权益产品 | false：非权益产品
     */
    public static boolean isFeePackageProduct(String vipProductClass) {
        return !isVipShipOrInsureProduct(vipProductClass);
    }

    /**
     * 是否惠享会员产品
     * @param vipProductClass   vip产品类型
     * @return  true:是惠享会员产品 | false：非惠享会员产品
     */
    public static boolean isVipShipOrInsureProduct(String vipProductClass) {
        return VipProductClassEnum.INSURE.name().equals(vipProductClass) || VipProductClassEnum.VIPSHIP.name().equals(vipProductClass);
    }

    /**
     * 取消权益订单
     *
     * @param uid        用户ID
     * @param bizSerial  业务流水
     */
    public void cancelEquityOrder(String uid, String bizSerial) {
        VipEquityCardOrderCancelReq req = new VipEquityCardOrderCancelReq();
        req.setRelatedSerial(bizSerial);
        req.setUid(uid);
        vipEquityCardOrderFeignClient.cancelOrder(req);
    }

    /**
     * 构建权益生成请求
     *
     * @param equityInfo        权益信息
     * @return
     */
    private VipTyingOpenReq buildVipTyingOpenReq(EquityCreateInput equityInfo) {
        VipTyingOpenReq vipTyingOpenReq = new VipTyingOpenReq();
        vipTyingOpenReq.setChannel(EQUITY_TYING_CHANNEL);
        vipTyingOpenReq.setScene(EQUITY_TYING_SCENE);
        vipTyingOpenReq.setRequestId(equityInfo.getBizSerial());
        vipTyingOpenReq.setUid(equityInfo.getUid());
        vipTyingOpenReq.setLoanOrderNo(equityInfo.getOrderNo());
        vipTyingOpenReq.setVipProduct(equityInfo.getEquityProductCd());
        vipTyingOpenReq.setToken(equityInfo.getEquityToken());
        vipTyingOpenReq.setAssetBank(equityInfo.getBank());
        vipTyingOpenReq.setLoanAmount(equityInfo.getLendAmount());
        vipTyingOpenReq.setLendSource(equityInfo.getLendSource());
        vipTyingOpenReq.setSceneType(equityInfo.getSceneType());
        return vipTyingOpenReq;
    }

}
